package com.graphlab.graphlab_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Représentation JSON d'un graphe complet (échangée avec le front Vue).
 * <p>
 * Pour une création / mise à jour, les {@code id} des sommets sont ceux choisis
 * par le client ; ils servent uniquement à relier les arêtes aux sommets.
 * Les vrais identifiants sont attribués par la base.
 * <p>
 * Les contraintes simples sont déclarées ici (Bean Validation) ; les règles qui
 * portent sur le graphe entier sont dans {@code GraphValidator}.
 */
public record GraphDto(
        Long id,

        @NotBlank(message = "Le nom du graphe est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String name,

        boolean directed,

        @Valid List<NodeDto> nodes,
        @Valid List<EdgeDto> edges
) {
    public record NodeDto(
            @NotNull(message = "Chaque sommet doit avoir un identifiant")
            Long id,

            @NotBlank(message = "Chaque sommet doit avoir un libellé")
            @Size(max = 20, message = "Un libellé ne doit pas dépasser 20 caractères")
            String label,

            Double x,
            Double y
    ) {}

    /** {@code source} et {@code target} sont des identifiants de sommets. */
    public record EdgeDto(
            Long id,

            @NotNull(message = "Une arête doit avoir un sommet source")
            Long source,

            @NotNull(message = "Une arête doit avoir un sommet cible")
            Long target,

            Double weight
    ) {}
}