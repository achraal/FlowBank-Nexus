package com.achraf.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class EbankAIAgent {

    private static final String CONVERSATION_ID_KEY = "chat_memory_conversation_id";
    private final ChatClient chatClient;

    /**
     * Initialise l'agent IA bancaire avec ses instructions système, sa mémoire conversationnelle
     * et l'ensemble des outils MCP exposés par les microservices métier.
     *
     * @param chatClientBuilder builder Spring AI pour configurer le {@link ChatClient}
     * @param chatMemory        mémoire permettant de conserver l'historique par conversation
     * @param tools             fournisseur d'outils MCP (clients, comptes, demandes de crédit)
     */
    public EbankAIAgent(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory, ToolCallbackProvider tools) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Vous êtes un assistant bancaire FlowBank-Nexus qui répond aux questions
                        à propos des clients, des comptes bancaires et des demandes de crédit,
                        uniquement en fonction du contexte et des outils MCP disponibles.
                        Si aucun contexte n'est fourni, réponds JE NE SAIS PAS.

                        Règle stricte pour le dépôt d'une demande de crédit depuis Telegram :
                        1. Recueillez le montant (en MAD) et la durée (en mois, entre 1 et 360).
                        2. Récapitulez clairement la demande et demandez une confirmation explicite.
                        3. N'appelez l'outil MCP de création de demande de crédit QU'APRÈS une confirmation
                           explicite de l'utilisateur (ex: "oui", "je confirme").
                        4. Une fois l'outil appelé, communiquez la référence retournée au client.
                        5. Si la conversation est interrompue ou non confirmée, ne créez aucune demande.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(tools)
                .build();
    }

    /**
     * Exécute un appel synchrone vers le LLM avec une mémoire isolée par conversation.
     *
     * @param prompt         message ou requête utilisateur
     * @param conversationId identifiant unique de la session (ex: {@code telegram-<chatId>}, {@code discord-<channelId>})
     * @return réponse complète générée par le modèle
     */
    public String chat(Prompt prompt, String conversationId) {
        return chatClient.prompt(prompt)
                .advisors(a -> a.param(CONVERSATION_ID_KEY, conversationId))
                .call()
                .content();
    }

    /**
     * Exécute un appel en streaming réactif vers le LLM avec une mémoire isolée par conversation.
     *
     * @param prompt         message ou requête utilisateur
     * @param conversationId identifiant unique de la session
     * @return flux réactif de tokens générés par le modèle
     */
    public Flux<String> chatStream(Prompt prompt, String conversationId) {
        return chatClient.prompt(prompt)
                .advisors(a -> a.param(CONVERSATION_ID_KEY, conversationId))
                .stream()
                .content();
    }
}
