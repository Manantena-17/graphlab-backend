package com.graphlab.graphlab_backend.exception;

/** Le graphe reçu viole une règle métier (boucle, doublon, sommet inconnu, trop grand...). */
public class InvalidGraphException extends RuntimeException {

    public InvalidGraphException(String message) {
        super(message);
    }
}