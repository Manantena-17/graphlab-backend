package com.graphlab.graphlab_backend.exception;

/** Le sommet demandé n'existe pas dans le graphe. Convertie en réponse 404. */
public class NodeNotFoundException extends RuntimeException {

    public NodeNotFoundException(Long nodeId) {
        super("Le sommet " + nodeId + " n'existe pas dans ce graphe.");
    }
}