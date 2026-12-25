package com.graphlab.graphlab_backend.analysis.traversal

/** Algorithmes de parcours disponibles, avec la structure de données qu'ils utilisent.  */
enum class TraversalAlgorithm(private val structure: String) {
    /** Parcours en largeur : utilise une FILE (premier entré, premier sorti).  */
    BFS("FILE"),

    /** Parcours en profondeur : utilise une PILE (dernier entré, premier sorti).  */
    DFS("PILE");

    /** Nom français de la structure de données (FILE ou PILE).  */
    fun structure(): String {
        return structure
    }
}