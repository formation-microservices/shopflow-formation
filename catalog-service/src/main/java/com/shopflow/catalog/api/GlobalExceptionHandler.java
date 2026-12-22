package com.shopflow.catalog.api;

import com.shopflow.catalog.domain.ProductNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/**
 * Format d'erreur standard RFC 9457 (application/problem+json).
 * Les erreurs de validation (@Valid) sont déjà converties en ProblemDetail
 * grâce à spring.mvc.problemdetails.enabled=true.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleNotFound(ProductNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Produit introuvable");
        problem.setType(URI.create("https://shopflow.ma/errors/product-not-found"));
        return problem;
    }
}
