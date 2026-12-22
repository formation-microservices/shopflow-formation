package com.shopflow.catalog.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

/** DTO d'entrée : on n'expose JAMAIS l'entité JPA directement dans l'API. */
public record CreateProductRequest(
        @NotBlank @Pattern(regexp = "[A-Z0-9-]{3,30}", message = "format SKU attendu : LETTRES-MAJ-123")
        String sku,
        @NotBlank String name,
        @NotNull @DecimalMin(value = "0.01") BigDecimal price) {
}
