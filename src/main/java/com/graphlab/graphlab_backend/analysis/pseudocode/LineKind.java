package com.graphlab.graphlab_backend.analysis.pseudocode;

/** Nature d'une ligne du pseudo-code du graphe. L'écran s'en sert pour savoir quelle ligne surligner. */
public enum LineKind {

    /** Création du graphe : « G ← nouveau graphe non orienté ». */
    BUILD_GRAPH,

    /** Ajout d'un sommet : « ajouterSommet(G, A) ». */
    ADD_VERTEX,

    /** Ajout d'une arête (ou d'un arc en orienté) : « ajouterArête(G, A, B) ». */
    ADD_EDGE,

    /** Liste d'adjacence d'un sommet : « A : B, C ». */
    ADJACENCY,

    /** Commentaire ou ligne vide. */
    COMMENT
}