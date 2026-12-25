package com.graphlab.graphlab_backend.analysis.traversal;

/** Nature d'une étape du parcours. Le front s'en sert pour choisir la ligne de pseudo-code à surligner. */
public enum StepType {

    /** Tous les sommets sont blancs, la file ou la pile est vide. */
    INIT,

    /** Le sommet de départ devient gris et entre dans la file ou la pile. */
    START,

    /** BFS : un sommet est défilé et son exploration commence. */
    EXPLORE,

    /** Une arête mène à un sommet blanc : il devient gris. */
    DISCOVER,

    /** Une arête mène à un sommet déjà découvert : on l'ignore. */
    SKIP,

    /** Tous les voisins d'un sommet ont été examinés : il devient noir. */
    FINISH,

    /** La file ou la pile est vide : le parcours est terminé. */
    END
}