package com.achraf.ebankbot.controllers;

import com.achraf.ebankbot.agents.EbankAIAgent;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * Contrôleur REST exposant l'assistant IA FlowBank-Nexus.
 * <p>
 * Sécurisé par Keycloak OAuth2 (JWT) : le rôle métier ({@code CLIENT} ou {@code CONSEILLER})
 * est extrait directement des claims du jeton d'authentification afin d'éviter toute usurpation
 * via les paramètres de requête.
 */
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
     * @param authentication jeton JWT Keycloak de l'utilisateur authentifié
     * @return réponse texte de l'assistant adaptée au rôle de l'utilisateur
     */
    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(
            @RequestParam(name = "query", defaultValue = "Good morning") String query,
            @RequestParam(name = "conversationId", defaultValue = "web-default") String conversationId,
            JwtAuthenticationToken authentication) {
        String role = extractRole(authentication);
        String email = extractEmail(authentication);
        String scopedConversationId = buildScopedConversationId(authentication, conversationId);
        return ebankAIAgent.chat(new Prompt(query), scopedConversationId, role, email);
    }

    /**
     * Endpoint REST en streaming (SSE/Text) pour recevoir la réponse progressivement.
     *
     * @param query          question de l'utilisateur
     * @param conversationId identifiant de session optionnel
     * @param authentication jeton JWT Keycloak de l'utilisateur authentifié
     * @return flux réactif contenant les fragments de réponse
     */
    @GetMapping(value = "/chatStream", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> chatStream(
            @RequestParam(name = "query", defaultValue = "Good morning") String query,
            @RequestParam(name = "conversationId", defaultValue = "web-default") String conversationId,
            JwtAuthenticationToken authentication) {
        String role = extractRole(authentication);
        String email = extractEmail(authentication);
        String scopedConversationId = buildScopedConversationId(authentication, conversationId);
        return ebankAIAgent.chatStream(new Prompt(query), scopedConversationId, role, email);
    }

    /**
     * Extrait l'adresse email depuis le claim {@code email} du JWT Keycloak.
     *
     * @param authentication jeton JWT Keycloak
     * @return email de l'utilisateur connecté, ou chaîne vide s'il est absent
     */
    private String extractEmail(JwtAuthenticationToken authentication) {
        if (authentication == null || authentication.getToken() == null) {
            return "";
        }
        String email = authentication.getToken().getClaimAsString("email");
        return email != null ? email : "";
    }

    /**
     * Extrait le rôle métier principal depuis le claim {@code realm_access.roles} du JWT Keycloak.
     *
     * @param authentication jeton JWT Keycloak
     * @return {@code "CONSEILLER"} si l'utilisateur possède le rôle {@code CONSEILLER} ou {@code ADMIN},
     *         sinon {@code "CLIENT"} par défaut
     */
    private String extractRole(JwtAuthenticationToken authentication) {
        if (authentication == null || authentication.getToken() == null) {
            return "CLIENT";
        }
        Map<String, Object> realmAccess = authentication.getToken().getClaimAsMap("realm_access");
        if (realmAccess == null) {
            return "CLIENT";
        }
        Object rolesObj = realmAccess.get("roles");
        Collection<?> roles = (rolesObj instanceof Collection<?> c) ? c : Collections.emptyList();

        boolean isAdvisor = roles.stream()
                .map(Object::toString)
                .anyMatch(r -> r.equalsIgnoreCase("CONSEILLER")
                        || r.equalsIgnoreCase("ADMIN")
                        || r.equalsIgnoreCase("ROLE_CONSEILLER")
                        || r.equalsIgnoreCase("ROLE_ADMIN"));

        return isAdvisor ? "CONSEILLER" : "CLIENT";
    }

    /**
     * Préfixe l'identifiant de conversation avec le {@code sub} Keycloak de l'utilisateur
     * pour garantir l'isolation stricte de l'historique {@code ChatMemory} entre utilisateurs.
     *
     * @param authentication jeton JWT Keycloak
     * @param conversationId identifiant de session fourni par le client web
     * @return identifiant de conversation isolé par utilisateur
     */
    private String buildScopedConversationId(JwtAuthenticationToken authentication, String conversationId) {
        if (authentication == null || authentication.getToken() == null) {
            return conversationId;
        }
        String subject = authentication.getToken().getSubject();
        return subject + ":" + conversationId;
    }
}
