package com.shopflow.order.config;

import com.shopflow.order.client.CatalogClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.time.Duration;

@Configuration
public class HttpClientConfig {

    /** Identité "machine" d'order-service : le token client_credentials est partagé par tous les appels. */
    private static final Authentication ORDER_SERVICE_PRINCIPAL =
            UsernamePasswordAuthenticationToken.authenticated("order-service", "N/A", AuthorityUtils.NO_AUTHORITIES);

    /**
     * Jour 2 : builder "load-balancé". L'URL http://catalog-service est résolue
     * via Eureka (nom logique -> liste d'instances -> round robin).
     */
    @Bean
    @LoadBalanced
    RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    CatalogClient catalogClient(@LoadBalanced RestClient.Builder builder,
                                @Value("${shopflow.catalog.base-url}") String baseUrl,
                                OAuth2AuthorizedClientManager authorizedClientManager) {
        // Règle n°1 d'un appel distant : TOUJOURS des timeouts explicites
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(3));

        // Jour 4 : ajoute automatiquement "Authorization: Bearer <token client_credentials>"
        var oauth2 = new OAuth2ClientHttpRequestInterceptor(authorizedClientManager);
        oauth2.setClientRegistrationIdResolver(request -> "catalog-client");
        oauth2.setPrincipalResolver(request -> ORDER_SERVICE_PRINCIPAL);

        RestClient restClient = builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(oauth2)
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(CatalogClient.class);
    }
}
