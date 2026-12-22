package com.shopflow.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * La gateway joue DEUX rôles :
 *  1) CLIENT OAuth2 (oauth2Login) : un navigateur est redirigé vers Keycloak, la gateway garde
 *     le token en session et le RELAIE aux services (filtre TokenRelay) -> le token n'est jamais
 *     exposé au JavaScript du navigateur (pattern "BFF").
 *  2) RESOURCE SERVER : un client technique (curl, Postman, mobile) peut envoyer directement
 *     "Authorization: Bearer ..." ; le header est simplement transmis aux services.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    SecurityWebFilterChain gatewaySecurity(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)   // formation ; avec un front SPA + session : activer le CSRF
                .authorizeExchange(ex -> ex
                        .pathMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .anyExchange().authenticated())
                .oauth2Login(Customizer.withDefaults())
                .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults()))
                .build();
    }
}
