package com.shopflow.order.api;

import com.shopflow.order.client.CatalogUnavailableException;
import com.shopflow.order.domain.OrderNotFoundException;
import com.shopflow.order.domain.ProductUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleNotFound(OrderNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Commande introuvable");
        return problem;
    }

    /** 422 : la requête est bien formée mais métierement impossible. */
    @ExceptionHandler(ProductUnavailableException.class)
    public ProblemDetail handleProductUnavailable(ProductUnavailableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(422), ex.getMessage());
        problem.setTitle("Produit indisponible");
        return problem;
    }

    /** 503 : dépendance technique en panne -> le client peut réessayer plus tard. */
    @ExceptionHandler(CatalogUnavailableException.class)
    public ProblemDetail handleCatalogDown(CatalogUnavailableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        problem.setTitle("Service catalogue indisponible");
        return problem;
    }
}
