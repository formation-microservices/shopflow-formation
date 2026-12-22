package com.shopflow.catalog;

import com.shopflow.catalog.api.ProductController;
import com.shopflow.catalog.config.ChaosProperties;
import com.shopflow.catalog.domain.Product;
import com.shopflow.catalog.domain.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test de TRANCHE (slice) : seule la couche web est chargée, le repository est simulé.
 * Rapide (pas de base, pas de serveur) -> idéal pour tester le contrat HTTP.
 */
@WebMvcTest(ProductController.class)
@EnableConfigurationProperties(ChaosProperties.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductRepository repository;

    @Test
    void returnsProductWhenSkuExists() throws Exception {
        given(repository.findBySku("CASQUE-BT"))
                .willReturn(Optional.of(new Product("CASQUE-BT", "Casque Bluetooth", new BigDecimal("899.00"))));

        mvc.perform(get("/api/products/CASQUE-BT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Casque Bluetooth"))
                .andExpect(jsonPath("$.price").value(899.00));
    }

    @Test
    void returnsProblemDetail404WhenSkuUnknown() throws Exception {
        given(repository.findBySku("INCONNU")).willReturn(Optional.empty());

        mvc.perform(get("/api/products/INCONNU"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Produit introuvable"));
    }

    @Test
    void rejectsInvalidProduct() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "sku": "bad sku", "name": "", "price": -5 }
                                """))
                .andExpect(status().isBadRequest());
    }
}
