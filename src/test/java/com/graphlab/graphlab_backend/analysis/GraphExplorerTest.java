package com.graphlab.graphlab_backend.analysis;

import com.graphlab.graphlab_backend.dto.ComponentsDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.dto.NodeRefDto;
import com.graphlab.graphlab_backend.dto.PathDto;
import com.graphlab.graphlab_backend.exception.NodeNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphExplorerTest {

    private static NodeDto node(long id, String label) {
        return new NodeDto(id, label, 0.0, 0.0);
    }

    private static EdgeDto edge(long source, long target) {
        return new EdgeDto(null, source, target, 1.0);
    }

    private static GraphDto graph(boolean directed, List<NodeDto> nodes, List<EdgeDto> edges) {
        return new GraphDto(null, "test", directed, nodes, edges);
    }

    private static List<NodeDto> nodes(String... labels) {
        return java.util.stream.IntStream.range(0, labels.length)
                .mapToObj(i -> node(i + 1, labels[i])).toList();
    }

    private static List<String> labels(List<NodeRefDto> refs) {
        return refs.stream().map(NodeRefDto::label).toList();
    }

    /* ------------------------------- Voisins ------------------------------- */

    @Test
    void voisinsEnNonOriente() {
        GraphDto g = graph(false, nodes("A", "B", "C"), List.of(edge(1, 2), edge(2, 3)));
        assertEquals(List.of("A", "C"), labels(GraphExplorer.neighbours(g, 2L)));
    }

    @Test
    void voisinsEnOrienteSontLesSuccesseurs() {
        GraphDto g = graph(true, nodes("A", "B", "C"), List.of(edge(1, 2), edge(3, 2)));
        assertEquals(List.of("B"), labels(GraphExplorer.neighbours(g, 1L)));
        assertTrue(GraphExplorer.neighbours(g, 2L).isEmpty());
    }

    @Test
    void voisinsDUnSommetInconnu() {
        GraphDto g = graph(false, nodes("A"), List.of());
        assertThrows(NodeNotFoundException.class, () -> GraphExplorer.neighbours(g, 99L));
    }

    /* -------------------------------- Chemin -------------------------------- */

    @Test
    void cheminLePlusCourtPrendLeRaccourci() {
        // A-B, B-C, C-D et le raccourci A-D
        GraphDto g = graph(false, nodes("A", "B", "C", "D"),
                List.of(edge(1, 2), edge(2, 3), edge(3, 4), edge(1, 4)));
        PathDto p = GraphExplorer.shortestPath(g, 1L, 4L);

        assertTrue(p.found());
        assertEquals(1, p.length());
        assertEquals(List.of("A", "D"), labels(p.nodes()));
    }

    @Test
    void cheminSurUneChaine() {
        GraphDto g = graph(false, nodes("A", "B", "C"), List.of(edge(1, 2), edge(2, 3)));
        PathDto p = GraphExplorer.shortestPath(g, 1L, 3L);

        assertEquals(2, p.length());
        assertEquals(List.of("A", "B", "C"), labels(p.nodes()));
    }

    @Test
    void aucunCheminEntreDeuxComposantes() {
        GraphDto g = graph(false, nodes("A", "B", "C"), List.of(edge(1, 2)));
        PathDto p = GraphExplorer.shortestPath(g, 1L, 3L);

        assertFalse(p.found());
        assertTrue(p.nodes().isEmpty());
    }

    @Test
    void cheminDUnSommetVersLuiMeme() {
        GraphDto g = graph(false, nodes("A"), List.of());
        PathDto p = GraphExplorer.shortestPath(g, 1L, 1L);

        assertTrue(p.found());
        assertEquals(0, p.length());
        assertEquals(List.of("A"), labels(p.nodes()));
    }

    @Test
    void cheminRespecteLeSensEnOriente() {
        GraphDto g = graph(true, nodes("A", "B"), List.of(edge(1, 2)));
        assertTrue(GraphExplorer.shortestPath(g, 1L, 2L).found());
        assertFalse(GraphExplorer.shortestPath(g, 2L, 1L).found());
    }

    @Test
    void cheminVersUnSommetInconnu() {
        GraphDto g = graph(false, nodes("A"), List.of());
        assertThrows(NodeNotFoundException.class, () -> GraphExplorer.shortestPath(g, 1L, 99L));
    }

    /* ------------------------------ Composantes ------------------------------ */

    @Test
    void composantesConnexes() {
        // {A,B}, {C,D}, {E}
        GraphDto g = graph(false, nodes("A", "B", "C", "D", "E"), List.of(edge(1, 2), edge(3, 4)));
        ComponentsDto c = GraphExplorer.components(g);

        assertEquals(3, c.count());
        assertEquals(List.of("A", "B"), labels(c.components().get(0)));
        assertEquals(List.of("C", "D"), labels(c.components().get(1)));
        assertEquals(List.of("E"), labels(c.components().get(2)));
    }

    @Test
    void grapheVideSansComposante() {
        assertEquals(0, GraphExplorer.components(graph(false, List.of(), List.of())).count());
    }

    /* --------------------------------- Cycle --------------------------------- */

    @Test
    void triangleNonOrienteAUnCycle() {
        GraphDto g = graph(false, nodes("A", "B", "C"), List.of(edge(1, 2), edge(2, 3), edge(1, 3)));
        assertTrue(GraphExplorer.hasCycle(g));
    }

    @Test
    void chaineNonOrienteeSansCycle() {
        GraphDto g = graph(false, nodes("A", "B", "C"), List.of(edge(1, 2), edge(2, 3)));
        assertFalse(GraphExplorer.hasCycle(g));
    }

    @Test
    void cheminOrienteSansCycle() {
        GraphDto g = graph(true, nodes("A", "B", "C"), List.of(edge(1, 2), edge(2, 3)));
        assertFalse(GraphExplorer.hasCycle(g));
    }

    @Test
    void cycleOriente() {
        GraphDto g = graph(true, nodes("A", "B", "C"), List.of(edge(1, 2), edge(2, 3), edge(3, 1)));
        assertTrue(GraphExplorer.hasCycle(g));
    }

    @Test
    void allerRetourOrienteEstUnCycle() {
        GraphDto g = graph(true, nodes("A", "B"), List.of(edge(1, 2), edge(2, 1)));
        assertTrue(GraphExplorer.hasCycle(g));
    }

    @Test
    void losangeOrienteSansCycleMalgreDeuxChemins() {
        // A->B, A->C, B->D, C->D : deux chemins vers D mais pas de cycle
        GraphDto g = graph(true, nodes("A", "B", "C", "D"),
                List.of(edge(1, 2), edge(1, 3), edge(2, 4), edge(3, 4)));
        assertFalse(GraphExplorer.hasCycle(g));
    }
}