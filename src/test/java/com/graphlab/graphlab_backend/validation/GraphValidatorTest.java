package com.graphlab.graphlab_backend.validation;

import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.exception.InvalidGraphException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphValidatorTest {

    private static NodeDto node(long id, String label) {
        return new NodeDto(id, label, 0.0, 0.0);
    }

    private static EdgeDto edge(long source, long target) {
        return new EdgeDto(null, source, target, 1.0);
    }

    private static GraphDto graph(boolean directed, List<NodeDto> nodes, List<EdgeDto> edges) {
        return new GraphDto(null, "test", directed, nodes, edges);
    }

    private static final List<NodeDto> ABC = List.of(node(1, "A"), node(2, "B"), node(3, "C"));

    private static String messageOf(GraphDto graph) {
        return assertThrows(InvalidGraphException.class, () -> GraphValidator.validate(graph)).getMessage();
    }

    @Test
    void accepteUnGrapheValide() {
        assertDoesNotThrow(() -> GraphValidator.validate(graph(false, ABC, List.of(edge(1, 2), edge(2, 3)))));
    }

    @Test
    void accepteUnGrapheVide() {
        assertDoesNotThrow(() -> GraphValidator.validate(graph(false, null, null)));
    }

    @Test
    void refuseUneBoucle() {
        assertTrue(messageOf(graph(false, ABC, List.of(edge(1, 1)))).contains("boucles"));
    }

    @Test
    void refuseUneAreteVersUnSommetInconnu() {
        assertTrue(messageOf(graph(false, ABC, List.of(edge(1, 99)))).contains("sommet inconnu"));
    }

    @Test
    void refuseLeDoublonInverseEnNonOriente() {
        assertTrue(messageOf(graph(false, ABC, List.of(edge(1, 2), edge(2, 1)))).contains("double"));
    }

    @Test
    void accepteLAllerRetourEnOriente() {
        assertDoesNotThrow(() -> GraphValidator.validate(graph(true, ABC, List.of(edge(1, 2), edge(2, 1)))));
    }

    @Test
    void refuseLeMemeSensDeuxFoisEnOriente() {
        assertThrows(InvalidGraphException.class,
                () -> GraphValidator.validate(graph(true, ABC, List.of(edge(1, 2), edge(1, 2)))));
    }

    @Test
    void refuseUnLibelleEnDouble() {
        List<NodeDto> nodes = List.of(node(1, "A"), node(2, " A "));
        assertTrue(messageOf(graph(false, nodes, List.of())).contains("Libellé"));
    }

    @Test
    void refuseUnIdentifiantEnDouble() {
        List<NodeDto> nodes = List.of(node(1, "A"), node(1, "B"));
        assertTrue(messageOf(graph(false, nodes, List.of())).contains("Identifiant"));
    }

    @Test
    void refuseUnPoidsNegatif() {
        EdgeDto negative = new EdgeDto(null, 1L, 2L, -3.0);
        assertThrows(InvalidGraphException.class,
                () -> GraphValidator.validate(graph(false, ABC, List.of(negative))));
    }

    @Test
    void refuseUnGrapheTropGrand() {
        List<NodeDto> nodes = new ArrayList<>();
        for (int i = 1; i <= GraphValidator.MAX_NODES + 1; i++) nodes.add(node(i, "N" + i));
        assertTrue(messageOf(graph(false, nodes, List.of())).contains("sommets"));
    }
}