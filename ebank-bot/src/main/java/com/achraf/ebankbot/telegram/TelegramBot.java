package com.achraf.ebankbot.telegram;

import com.achraf.ebankbot.agents.EbankAIAgent;
import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.client.RestClient;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Message;
import reactor.core.publisher.Flux;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    @Value("${telegram.token}")
    private String telegramBotToken;

    private final RestClient restClient = RestClient.create("http://localhost:8084");
    private final EbankAIAgent ebankAIAgent;
    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);

    /**
     * Constructeur du bot Telegram injectant l'agent IA bancaire.
     *
     * @param ebankAIAgent service orchestrant les appels vers le LLM et les outils MCP
     */
    public TelegramBot(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;
    }

    /**
     * Enregistre le bot auprès de l'API Telegram au démarrage du contexte Spring.
     */
    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Convertit le Markdown simple généré par le LLM (**gras**, `code`) en HTML valide
     * pour Telegram, tout en préservant les balises HTML déjà présentes (<b>, <code>, <i>).
     */
    private String markdownToTelegramHtml(String text) {
        if (text == null) return "";
        // Convertit le Markdown simple en HTML sans écraser les balises HTML existantes
        return text
                .replaceAll("<strong>(.*?)</strong>", "<b>$1</b>")
                .replaceAll("<em>(.*?)</em>", "<i>$1</i>")
                .replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>")
                .replaceAll("`([^`]+)`", "<code>$1</code>");
    }


    /**
     * Traite les messages entrants (texte et images) depuis Telegram, isole la mémoire
     * par {@code chatId} et renvoie la réponse générée par l'agent IA.
     *
     * @param telegramRequest mise à jour reçue de l'API Telegram
     */
    @Override
    public void onUpdateReceived(Update telegramRequest) {
        if (!telegramRequest.hasMessage()) return;
        Long chatId = telegramRequest.getMessage().getChatId();
        try {
            String messageText = telegramRequest.getMessage().getText();
            if (messageText != null && (messageText.startsWith("/link ") || messageText.startsWith("/start "))) {
                String code = messageText.substring(messageText.indexOf(' ') + 1).trim();
                handleAccountLink(chatId, code);
                return;
            }
            List<PhotoSize> photos = telegramRequest.getMessage().getPhoto();
            List<Media> mediaList = new ArrayList<>();
            String caption = null;

            if (photos != null && !photos.isEmpty()) {
                caption = telegramRequest.getMessage().getCaption();
                if (caption == null) caption = "What do you see in this image";

                // Récupérer la photo de la plus haute qualité (la dernière de la liste)
                PhotoSize ps = photos.get(photos.size() - 1);
                GetFile getFile = new GetFile();
                getFile.setFileId(ps.getFileId());
                File file = execute(getFile);

                String textUrl = "https://api.telegram.org/file/bot" + getBotToken() + "/" + file.getFilePath();
                mediaList.add(new Media(MimeTypeUtils.IMAGE_PNG, new UrlResource(new URL(textUrl))));
            }

            String query = messageText != null ? messageText : caption;
            String enrichedQuery = (query != null ? query : "Analyse cette image.")
                    + "\n[Contexte technique : telegramChatId=" + chatId + "]";

            UserMessage.Builder userMessageBuilder = UserMessage.builder().text(enrichedQuery);
            mediaList.forEach(userMessageBuilder::media);

            streamAnswerToTelegram(chatId, new Prompt(userMessageBuilder.build()), "telegram-" + chatId);
        } catch (Exception e) {
            log.error("Erreur lors du traitement du message Telegram (chatId={}) : {}", chatId, e.getMessage(), e);
            try {
                String msg = e.getMessage() != null && (
                        e.getMessage().contains("Connection refused") ||
                                e.getMessage().contains("8084") ||
                                e.getMessage().contains("503")
                )
                        ? "Le service de crédit est temporairement indisponible. Aucune demande n'a été créée. Veuillez réessayer dans quelques instants."
                        : "Une erreur est survenue lors du traitement de votre demande. Veuillez réessayer plus tard.";
                sendTextMessage(chatId, msg);
            } catch (TelegramApiException ignored) {
            }
        }
    }

    /**
     * Envoie un message initial puis le met à jour progressivement (throttling ~900 ms)
     * au fur et à mesure de la génération des tokens par {@link EbankAIAgent#chatStream}.
     *
     * @param chatId         identifiant du chat Telegram destinataire
     * @param prompt         prompt enrichi avec le contexte utilisateur
     * @param conversationId identifiant unique de la session mémoire
     */
    private void streamAnswerToTelegram(long chatId, Prompt prompt, String conversationId) {
        try {
            Message sentMessage = execute(new SendMessage(String.valueOf(chatId), "⏳ Réflexion en cours..."));
            Integer messageId = sentMessage.getMessageId();

            StringBuilder fullText = new StringBuilder();
            AtomicLong lastEditTime = new AtomicLong(0);
            AtomicReference<String> lastSentText = new AtomicReference<>("");

            Flux<String> stream = ebankAIAgent.chatStream(prompt, conversationId, "CLIENT", "");

            stream.doOnNext(chunk -> {
                        if (chunk == null || chunk.isEmpty()) return;
                        fullText.append(chunk);

                        long now = System.currentTimeMillis();
                        // Limite l'appel à EditMessageText à ~1 fois toutes les 900 ms pour éviter le rate-limit Telegram
                        if (now - lastEditTime.get() > 900) {
                            String current = fullText.toString().trim();
                            if (!current.isEmpty() && !current.equals(lastSentText.get())) {
                                editMessage(chatId, messageId, current + " ▌", false);
                                lastSentText.set(current);
                                lastEditTime.set(now);
                            }
                        }
                    })
                    .doOnComplete(() -> {
                        String finalText = fullText.toString().trim();
                        if (finalText.isEmpty()) {
                            finalText = "Je n'ai pas pu générer de réponse. Veuillez réessayer.";
                        }
                        // Telegram limite un message à 4096 caractères
                        if (finalText.length() > 4096) {
                            finalText = finalText.substring(0, 4093) + "...";
                        }
                        editMessage(chatId, messageId, finalText, true);
                    })
                    .doOnError(error -> {
                        log.error("Erreur streaming Telegram (chatId={}) : {}", chatId, error.getMessage(), error);
                        String errMsg = error.getMessage() != null && (
                                error.getMessage().contains("Connection refused") ||
                                        error.getMessage().contains("8084") ||
                                        error.getMessage().contains("503")
                        )
                                ? "Le service de crédit est temporairement indisponible. Aucune demande n'a été créée. Veuillez réessayer dans quelques instants."
                                : "Une erreur est survenue lors de la génération de la réponse.";
                        editMessage(chatId, messageId, errMsg, false);
                    })
                    .subscribe();
        } catch (TelegramApiException e) {
            log.error("Impossible d'envoyer le message initial Telegram (chatId={})", chatId, e);
        }
    }

    /**
     * Modifie le contenu d'un message Telegram existant sans bloquer le flux en cas d'erreur mineure.
     *
     * @param chatId    identifiant du chat
     * @param messageId identifiant du message à mettre à jour
     * @param text      nouveau texte à afficher
     */
    private void editMessage(long chatId, int messageId, String text, boolean asHtml) {
        try {
            EditMessageText edit = new EditMessageText();
            edit.setChatId(String.valueOf(chatId));
            edit.setMessageId(messageId);
            edit.setText(asHtml ? markdownToTelegramHtml(text) : text);
            if (asHtml) {
                edit.setParseMode("HTML");
            }
            execute(edit);
        } catch (TelegramApiException e) {
            if (asHtml) {
                // Filet de sécurité : si le HTML est invalide, on renvoie en texte brut
                editMessage(chatId, messageId, text, false);
            } else {
                log.debug("Mise à jour du message Telegram ignorée : {}", e.getMessage());
            }
        }
    }

    /**
     * Retourne le nom d'utilisateur public du bot Telegram.
     *
     * @return nom d'utilisateur enregistré auprès de BotFather
     */
    @Override
    public String getBotUsername() {
        return "EMSIAIBot";
    }

    /**
     * Retourne le jeton d'authentification du bot Telegram chargé depuis la configuration.
     *
     * @return token secret du bot Telegram
     */
    @Override
    public String getBotToken() {
        return telegramBotToken;
    }

    /**
     * Envoie un message texte au chat Telegram spécifié.
     *
     * @param chatId identifiant du chat destinataire
     * @param text   contenu du message à envoyer
     * @throws TelegramApiException si l'envoi échoue auprès de l'API Telegram
     */
    public void sendTextMessage(long chatId, String text) throws TelegramApiException {
        SendMessage sendMessage = new SendMessage(String.valueOf(chatId), text);
        sendMessage.setParseMode("HTML");
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            // Filet de sécurité : si le LLM génère une balise HTML invalide, on renvoie en texte brut
            sendMessage.setParseMode(null);
            execute(sendMessage);
        }
    }

    /**
     * Affiche l'indicateur « en train d'écrire... » dans le chat Telegram pendant le traitement IA.
     *
     * @param chatId identifiant du chat cible
     * @throws TelegramApiException si l'envoi de l'action échoue auprès de l'API Telegram
     */
    private void sendTypingQuestion(long chatId) throws TelegramApiException {
        SendChatAction sendChatAction = new SendChatAction();
        sendChatAction.setChatId(String.valueOf(chatId));
        sendChatAction.setAction(ActionType.TYPING);
        execute(sendChatAction);
    }

    /**
     * Associe le compte Telegram courant à l'identité E-Bank via le code généré depuis Angular.
     *
     * @param chatId identifiant du chat Telegram
     * @param code   code temporaire envoyé après {@code /link} ou {@code /start}
     */
    private void handleAccountLink(Long chatId, String code) throws TelegramApiException {
        try {
            restClient.post()
                    .uri("/telegram/confirm-link")
                    .body(java.util.Map.of("linkingCode", code, "telegramChatId", chatId))
                    .retrieve()
                    .toBodilessEntity();
            sendTextMessage(chatId, "Votre compte Telegram est maintenant associé à votre compte E-Bank !");
        } catch (Exception e) {
            sendTextMessage(chatId, "Échec de l'association : code invalide ou expiré. Générez un nouveau code depuis votre espace Angular.");
        }
    }
}
