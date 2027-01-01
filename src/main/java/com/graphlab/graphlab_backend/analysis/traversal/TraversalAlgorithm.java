package com.graphlab.graphlab_backend.analysis.traversal;

/** Algorithmes de parcours disponibles, avec la structure de données qu'ils utilisent. */
public enum TraversalAlgorithm {

    /** Parcours en largeur : utilise une FILE (premier entré, premier sorti). */
    BFS("FILE"),

    /** Parcours en profondeur : utilise une PILE (dernier entré, premier sorti). */
    DFS("PILE");

    private final String structure;

    TraversalAlgorithm(String structure) {
        this.structure = structure;
    }

    /** Nom français de la structure de données (FILE ou PILE). */
    public String structure() {
        return structure;
    }
}