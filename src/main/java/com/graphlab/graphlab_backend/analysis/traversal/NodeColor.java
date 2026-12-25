package com.graphlab.graphlab_backend.analysis.traversal;

/**
 * États de marquage d'un sommet pendant un parcours (convention du sujet d'examen).
 */
public enum NodeColor {

    /** Non visité : le sommet n'a pas encore été découvert. */
    WHITE,

    /** Découvert : le sommet est dans la file (BFS) ou la pile (DFS), son exploration n'est pas terminée. */
    GRAY,

    /** Entièrement exploré : tous ses voisins ont été examinés. */
    BLACK
}