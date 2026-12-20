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

    public EbankAIAgent(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory, ToolCallbackProvider tools) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Vous êtes un assistant qui se charge de répondre aux questions
                        de l'utilisateur à propos des clients et des comptes bancaires,
                        en fonction du contexte fourni. Si aucun contexte n'est fourni,
                        répond JE NE SAIS PAS
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(tools)
                .build();
    }

    /**
     * Exécute un appel synchrone vers le LLM avec une mémoire isolée par conversation.
     *
     * @param prompt         message ou requête utilisateur
     * @param conversationId identifiant unique de la session (ex: chatId Telegram, channelId Discord)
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
