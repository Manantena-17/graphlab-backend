package com.graphlab.graphlab_backend.dto;

import java.util.List;

/**
 * Résultat d'une recherche de chemin.
 *
 * @param found  vrai si un chemin existe
 * @param length longueur en nombre d'arêtes (0 si départ = arrivée ou si aucun chemin)
 * @param nodes  sommets du chemin, du départ à l'arrivée (liste vide si aucun chemin)
 */
public record PathDto(boolean found, int length, List<NodeRefDto> nodes) {}