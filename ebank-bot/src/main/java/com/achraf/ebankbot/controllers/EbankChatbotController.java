package com.achraf.ebankbot.controllers;

import com.achraf.ebankbot.agents.EbankAIAgent;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class EbankChatbotController {

    private final EbankAIAgent ebankAIAgent;

    public EbankChatbotController(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;
    }

    /**
     * Endpoint REST synchrone pour interroger l'assistant IA.
     *
     * @param query          question de l'utilisateur
     * @param conversationId identifiant de session optionnel (permet d'isoler l'historique)
     * @return réponse texte de l'assistant
     */
    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(
            @RequestParam(name = "query", defaultValue = "Good morning") String query,
            @RequestParam(name = "conversationId", defaultValue = "web-default") String conversationId) {
        return ebankAIAgent.chat(new Prompt(query), conversationId);
    }

    /**
     * Endpoint REST en streaming (SSE/Text) pour recevoir la réponse progressivement.
     *
     * @param query          question de l'utilisateur
     * @param conversationId identifiant de session optionnel
     * @return flux réactif contenant les fragments de réponse
     */
    @GetMapping(value = "/chatStream", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> chatStream(
            @RequestParam(name = "query", defaultValue = "Good morning") String query,
            @RequestParam(name = "conversationId", defaultValue = "web-default") String conversationId) {
        return ebankAIAgent.chatStream(new Prompt(query), conversationId);
    }
}
