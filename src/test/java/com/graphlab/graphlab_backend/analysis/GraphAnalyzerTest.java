package com.graphlab.graphlab_backend.analysis;

import com.graphlab.graphlab_backend.dto.GraphAnalysisDto;
import com.graphlab.graphlab_backend.dto.GraphAnalysisDto.NodeDegreeDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.exception.InvalidGraphException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphAnalyzerTest {

    private static NodeDto node(long id, String label) {
        return new NodeDto(id, label, 0.0, 0.0);
    }

    private static EdgeDto edge(long source, long target) {
        return new EdgeDto(null, source, target, 1.0);
    }

    private static GraphDto graph(boolean directed, List<NodeDto> nodes, List<EdgeDto> edges) {
        return new GraphDto(null, "test", directed, nodes, edges);
    }

    private static NodeDegreeDto degreeOf(GraphAnalysisDto result, String label) {
        return result.degrees().stream().filter(d -> d.label().equals(label)).findFirst().orElseThrow();
    }

    @Test
    void triangleEstConnexeEtChaqueSommetADegreDeux() {
        GraphAnalysisDto r = GraphAnalyzer.analyze(graph(false,
                List.of(node(1, "A"), node(2, "B"), node(3, "C")),
                List.of(edge(1, 2), edge(2, 3), edge(1, 3))));

        assertEquals(3, r.order());
        assertEquals(3, r.size());
        assertTrue(r.connected());
        assertEquals(1, r.componentCount());
        assertTrue(r.hasCycle());
        assertTrue(r.degrees().stream().allMatch(d -> d.degree() == 2));
    }

    @Test
    void grapheNonConnexeAvecSommetIsole() {
        GraphAnalysisDto r = GraphAnalyzer.analyze(graph(false,
                List.of(node(1, "A"), node(2, "B"), node(3, "C"), node(4, "D"), node(5, "E")),
                List.of(edge(1, 2), edge(3, 4))));

        assertFalse(r.connected());
        assertEquals(3, r.componentCount()); // {A,B}, {C,D}, {E}
        assertEquals(0, degreeOf(r, "E").degree());
    }

    @Test
    void grapheVideNEstPasConnexe() {
        GraphAnalysisDto r = GraphAnalyzer.analyze(graph(false, List.of(), List.of()));

        assertEquals(0, r.order());
        assertEquals(0, r.size());
        assertEquals(0, r.componentCount());
        assertFalse(r.connected());
    }

    @Test
    void unSeulSommetEstConnexe() {
        GraphAnalysisDto r = GraphAnalyzer.analyze(graph(false, List.of(node(1, "A")), List.of()));

        assertTrue(r.connected());
        assertEquals(1, r.componentCount());
    }

    @Test
    void degresEntrantEtSortantEnOriente() {
        // A -> B, A -> C
        GraphAnalysisDto r = GraphAnalyzer.analyze(graph(true,
                List.of(node(1, "A"), node(2, "B"), node(3, "C")),
                List.of(edge(1, 2), edge(1, 3))));

        NodeDegreeDto a = degreeOf(r, "A");
        assertEquals(2, a.outDegree());
        assertEquals(0, a.inDegree());
        assertEquals(2, a.degree());
        assertEquals(1, degreeOf(r, "B").inDegree());
        assertTrue(r.connected()); // connexité faible : le sens est ignoré
    }

    @Test
    void degresEntrantEtSortantAbsentsEnNonOriente() {
        GraphAnalysisDto r = GraphAnalyzer.analyze(graph(false,
                List.of(node(1, "A"), node(2, "B")), List.of(edge(1, 2))));

        assertNull(degreeOf(r, "A").inDegree());
        assertNull(degreeOf(r, "A").outDegree());
    }

    @Test
    void refuseUnGrapheIncoherent() {
        GraphDto invalid = graph(false, List.of(node(1, "A")), List.of(edge(1, 42)));
        assertThrows(InvalidGraphException.class, () -> GraphAnalyzer.analyze(invalid));
    }

    @Test
    void chaineSansCycle() {
        GraphAnalysisDto r = GraphAnalyzer.analyze(graph(false,
                List.of(node(1, "A"), node(2, "B"), node(3, "C")),
                List.of(edge(1, 2), edge(2, 3))));

        assertFalse(r.hasCycle());
    }
}