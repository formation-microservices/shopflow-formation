package com.shopflow.gateway;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Page d'accueil après login (http://localhost:8080) : montre qui est connecté. */
@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home(@AuthenticationPrincipal OidcUser user) {
        if (user == null) {
            return Map.of("message", "Authentifié par Bearer token (pas de session navigateur)");
        }
        return Map.of(
                "message", "Bienvenue " + user.getPreferredUsername() + " !",
                "email", String.valueOf(user.getEmail()),
                "essayez", "http://localhost:8080/api/orders  (le token est relayé automatiquement)");
    }
}
