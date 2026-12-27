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
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    @Value("${telegram.token}")
    private String telegramBotToken;

    private final RestClient restClient = RestClient.create("http://localhost:8084");
    private final EbankAIAgent ebankAIAgent;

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

            sendTypingQuestion(chatId);
            String answer = ebankAIAgent.chat(new Prompt(userMessageBuilder.build()), "telegram-" + chatId);
            sendTextMessage(chatId, answer);
        } catch (Exception e) {
            try {
                sendTextMessage(chatId, "Une erreur est survenue lors du traitement de votre demande.");
            } catch (TelegramApiException ignored) {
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
