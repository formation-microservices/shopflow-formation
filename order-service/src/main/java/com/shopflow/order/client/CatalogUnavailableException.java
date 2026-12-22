package com.shopflow.order.client;

/** Panne TECHNIQUE du catalogue (timeout, erreur 5xx, circuit ouvert). */
public class CatalogUnavailableException extends RuntimeException {

    public CatalogUnavailableException(Throwable cause) {
        super("Le catalogue est momentanément indisponible, réessayez dans quelques instants", cause);
    }
}
