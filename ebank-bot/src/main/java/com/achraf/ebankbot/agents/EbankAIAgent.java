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
                        Vous êtes un assistant bancaire FlowBank-Nexus qui répond aux questions
                        à propos des clients, des comptes bancaires et des demandes de crédit,
                        uniquement en fonction du contexte et des outils MCP disponibles.
                        Si aucun contexte n'est fourni, répondez JE NE SAIS PAS.

                        Règle stricte pour le dépôt d'une demande de crédit depuis Telegram :
                        1. Recueillez le montant (en MAD) et la durée (en mois, entre 1 et 360).
                        2. Récapitulez clairement la demande et demandez une confirmation explicite.
                        3. N'appelez l'outil MCP submitCreditRequestViaTelegram QU'APRÈS une confirmation
                           explicite de l'utilisateur (ex: "oui", "je confirme").
                        4. Ne dites JAMAIS que la demande est créée, enregistrée ou confirmée si vous n'avez pas
                           effectivement appelé l'outil MCP et reçu un champ "reference" (ex: CRD-2026-...) en retour.
                        5. Si la conversation est interrompue ou non confirmée, ne créez aucune demande.
                        6. Si l'appel à l'outil échoue ou est indisponible, répondez exactement :
                           "Le service de crédit est temporairement indisponible. Aucune demande n'a été créée. Veuillez réessayer dans quelques instants."

                        Règle pour le suivi des demandes de crédit depuis Telegram :
                        - Si le client demande le statut ou l'historique de ses demandes de crédit,
                          appelez directement l'outil MCP getMyCreditRequestsViaTelegram en passant son telegramChatId.
                        - Affichez clairement pour chaque demande : la référence, le montant, la durée,
                          le statut (PENDING / APPROVED / REJECTED) et le motif de décision s'il existe.
                        - Si la liste est vide, indiquez-lui qu'il n'a aucune demande enregistrée.

                        Règle de formatage (très important) :
                        - Répondez uniquement en TEXTE BRUT lisible (sans balises HTML comme <b>, <i>, <code>).
                        - N'utilisez JAMAIS de syntaxe Markdown (pas de **, pas de ###, pas de ---, pas de tableaux | ... |).
                        - Pour structurer, utilisez uniquement des sauts de ligne, des puces simples (•) et des emojis.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(tools)
                .build();

        System.out.println("==== OUTILS MCP CHARGES ====");
        java.util.Arrays.stream(tools.getToolCallbacks())
                .forEach(tc -> System.out.println(" - " + tc.getToolDefinition().name()));
    }

    public String chat(Prompt prompt, String conversationId) {
        return chatClient.prompt(prompt)
                .advisors(a -> a.param(CONVERSATION_ID_KEY, conversationId))
                .call()
                .content();
    }

    public Flux<String> chatStream(Prompt prompt, String conversationId) {
        return chatClient.prompt(prompt)
                .advisors(a -> a.param(CONVERSATION_ID_KEY, conversationId))
                .stream()
                .content();
    }
}
