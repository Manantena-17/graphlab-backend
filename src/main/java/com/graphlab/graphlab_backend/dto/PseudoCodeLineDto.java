package com.graphlab.graphlab_backend.dto;

import com.graphlab.graphlab_backend.analysis.pseudocode.LineKind;

/**
 * Une ligne du pseudo-code du graphe.
 *
 * @param kind   nature de la ligne
 * @param text   le texte à afficher (chaîne vide pour une ligne blanche)
 * @param nodeId sommet concerné (lignes ADD_VERTEX et ADJACENCY), sinon null
 * @param edge   arête concernée (lignes ADD_EDGE), sinon null
 */
public record PseudoCodeLineDto(LineKind kind, String text, Long nodeId, EdgeRefDto edge) {}