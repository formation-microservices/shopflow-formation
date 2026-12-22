package com.shopflow.catalog.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Keycloak place les rôles du realm dans le claim :  "realm_access": { "roles": ["USER","ADMIN"] }
 * Spring Security, lui, attend des GrantedAuthority "ROLE_USER", "ROLE_ADMIN".
 * Ce convertisseur fait le pont (sinon hasRole("ADMIN") ne marche jamais !).
 */
public final class KeycloakJwtConverter {

    private KeycloakJwtConverter() {
    }

    public static JwtAuthenticationConverter create() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(KeycloakJwtConverter::realmRoles);
        converter.setPrincipalClaimName("preferred_username");   // "alice" plutôt qu'un UUID
        return converter;
    }

    @SuppressWarnings("unchecked")
    static Collection<GrantedAuthority> realmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?>)) {
            return List.of();
        }
        return ((Collection<String>) realmAccess.get("roles")).stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }
}
