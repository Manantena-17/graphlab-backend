package com.graphlab.graphlab_backend.analysis.pseudocode;

import com.graphlab.graphlab_backend.dto.EdgeRefDto;
import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.dto.PseudoCodeLineDto;
import com.graphlab.graphlab_backend.exception.InvalidGraphException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GraphDescriberTest {

    private static List<NodeDto> nodes(String... labels) {
        return IntStream.range(0, labels.length)
                .mapToObj(i -> new NodeDto((long) i + 1, labels[i], 0.0, 0.0)).toList();
    }

    private static EdgeDto edge(long source, long target) {
        return new EdgeDto(null, source, target, 1.0);
    }

    private static GraphDto graph(boolean directed, List<NodeDto> nodes, List<EdgeDto> edges) {
        return new GraphDto(null, "test", directed, nodes, edges);
    }

    private static List<String> texts(GraphDto graph) {
        return GraphDescriber.describe(graph).lines().stream().map(PseudoCodeLineDto::text).toList();
    }

    private static List<PseudoCodeLineDto> linesOf(GraphDto graph, LineKind kind) {
        return GraphDescriber.describe(graph).lines().stream().filter(l -> l.kind() == kind).toList();
    }

    @Test
    void decritUnGrapheNonOriente() {
        GraphDto g = graph(false, nodes("A", "B", "C", "D"), List.of(edge(1, 2), edge(1, 3), edge(2, 4)));

        assertEquals(List.of(
                "G ← nouveau graphe non orienté",
                "ajouterSommet(G, A)",
                "ajouterSommet(G, B)",
                "ajouterSommet(G, C)",
                "ajouterSommet(G, D)",
                "ajouterArête(G, A, B)",
                "ajouterArête(G, A, C)",
                "ajouterArête(G, B, D)",
                "",
                "// Listes d'adjacence",
                "A : B, C",
                "B : A, D",
                "C : A",
                "D : B",
                "",
                "// Ordre n = 4, taille m = 3"), texts(g));
    }

    @Test
    void decritUnGrapheOriente() {
        // A -> B, A -> C, C -> B
        GraphDto g = graph(true, nodes("A", "B", "C"), List.of(edge(1, 2), edge(1, 3), edge(3, 2)));
        List<String> texts = texts(g);

        assertEquals("G ← nouveau graphe orienté", texts.get(0));
        assertEquals("ajouterArc(G, A, B)", texts.get(4));
        assertEquals(List.of("A → B, C", "B → ∅", "C → B"), texts.subList(9, 12));
    }

    @Test
    void unSommetIsoleAUneListeVide() {
        GraphDto g = graph(false, nodes("A", "B", "E"), List.of(edge(1, 2)));

        assertEquals(List.of("A : B", "B : A", "E : ∅"),
                linesOf(g, LineKind.ADJACENCY).stream().map(PseudoCodeLineDto::text).toList());
    }

    @Test
    void trieLesVoisinsParLibelleSansChangerLOrdreDeConstruction() {
        // Les arêtes sont dessinées A-C puis A-B, mais la liste d'adjacence est alphabétique.
        GraphDto g = graph(false, nodes("A", "B", "C"), List.of(edge(1, 3), edge(1, 2)));
        List<String> texts = texts(g);

        assertEquals(List.of("ajouterArête(G, A, C)", "ajouterArête(G, A, B)"), texts.subList(4, 6));
        assertEquals("A : B, C", linesOf(g, LineKind.ADJACENCY).get(0).text());
    }

    @Test
    void unGrapheVideNAQueSaCreation() {
        assertEquals(List.of("G ← nouveau graphe non orienté", "// Le graphe est vide : ajoutez des sommets."),
                texts(graph(false, List.of(), List.of())));
    }

    @Test
    void chaqueLigneIndiqueLeSommetOuLAreteConcernee() {
        GraphDto g = graph(false, nodes("A", "B"), List.of(edge(1, 2)));

        PseudoCodeLineDto vertex = linesOf(g, LineKind.ADD_VERTEX).get(1);
        assertEquals(2L, vertex.nodeId());
        assertNull(vertex.edge());

        PseudoCodeLineDto edgeLine = linesOf(g, LineKind.ADD_EDGE).get(0);
        assertEquals(new EdgeRefDto(1L, 2L), edgeLine.edge());
        assertNull(edgeLine.nodeId());

        PseudoCodeLineDto adjacency = linesOf(g, LineKind.ADJACENCY).get(0);
        assertEquals(1L, adjacency.nodeId());

        assertNull(linesOf(g, LineKind.BUILD_GRAPH).get(0).nodeId());
    }

    @Test
    void refuseUnGrapheIncoherent() {
        GraphDto withLoop = graph(false, nodes("A"), List.of(edge(1, 1)));
        assertThrows(InvalidGraphException.class, () -> GraphDescriber.describe(withLoop));
    }
}