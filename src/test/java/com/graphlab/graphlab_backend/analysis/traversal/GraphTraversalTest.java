package com.graphlab.graphlab_backend.analysis.traversal;

import com.graphlab.graphlab_backend.dto.GraphDto;
import com.graphlab.graphlab_backend.dto.GraphDto.EdgeDto;
import com.graphlab.graphlab_backend.dto.GraphDto.NodeDto;
import com.graphlab.graphlab_backend.dto.NodeRefDto;
import com.graphlab.graphlab_backend.dto.TraversalResultDto;
import com.graphlab.graphlab_backend.dto.TraversalStepDto;
import com.graphlab.graphlab_backend.exception.NodeNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphTraversalTest {

    private static NodeDto node(long id, String label) {
        return new NodeDto(id, label, 0.0, 0.0);
    }

    private static EdgeDto edge(long source, long target) {
        return new EdgeDto(null, source, target, 1.0);
    }

    private static List<NodeDto> nodes(String... labels) {
        return IntStream.range(0, labels.length).mapToObj(i -> node(i + 1, labels[i])).toList();
    }

    private static GraphDto graph(boolean directed, List<NodeDto> nodes, List<EdgeDto> edges) {
        return new GraphDto(null, "test", directed, nodes, edges);
    }

    /** Losange : A-B, A-C, B-D, C-D. Identifiants : A=1, B=2, C=3, D=4. */
    private static GraphDto diamond() {
        return graph(false, nodes("A", "B", "C", "D"),
                List.of(edge(1, 2), edge(1, 3), edge(2, 4), edge(3, 4)));
    }

    private static List<String> labels(List<NodeRefDto> refs) {
        return refs.stream().map(NodeRefDto::label).toList();
    }

    private static TraversalStepDto last(TraversalResultDto result) {
        return result.steps().get(result.steps().size() - 1);
    }

    /* ---------------------------------- BFS ---------------------------------- */

    @Test
    void bfsVisiteParNiveaux() {
        TraversalResultDto r = GraphTraversal.run(diamond(), TraversalAlgorithm.BFS, 1L);

        assertEquals(List.of("A", "B", "C", "D"), labels(r.visitOrder()));
        assertEquals("FILE", r.structure());
    }

    @Test
    void bfsEnchainementDesEtapesSurUneSeuleArete() {
        GraphDto g = graph(false, nodes("A", "B"), List.of(edge(1, 2)));
        TraversalResultDto r = GraphTraversal.run(g, TraversalAlgorithm.BFS, 1L);

        List<StepType> types = r.steps().stream().map(TraversalStepDto::type).toList();
        assertEquals(List.of(StepType.INIT, StepType.START, StepType.EXPLORE, StepType.DISCOVER,
                StepType.FINISH, StepType.EXPLORE, StepType.SKIP, StepType.FINISH, StepType.END), types);
    }

    @Test
    void bfsEvolutionDeLaFile() {
        TraversalResultDto r = GraphTraversal.run(diamond(), TraversalAlgorithm.BFS, 1L);

        assertEquals(List.of(), r.steps().get(0).frontier());          // INIT : file vide
        assertEquals(List.of(1L), r.steps().get(1).frontier());        // START : [A]
        assertEquals(List.of(), r.steps().get(2).frontier());          // EXPLORE A : A défilé
        assertEquals(List.of(2L), r.steps().get(3).frontier());        // DISCOVER B : [B]
        assertEquals(List.of(2L, 3L), r.steps().get(4).frontier());    // DISCOVER C : [B, C]
        assertEquals(List.of(), last(r).frontier());                   // fin : file vide
    }

    /* ---------------------------------- DFS ---------------------------------- */

    @Test
    void dfsDescendAvantDeRevenirEnArriere() {
        TraversalResultDto r = GraphTraversal.run(diamond(), TraversalAlgorithm.DFS, 1L);

        // A -> B -> D -> (retour) -> C : différent du BFS (A, B, C, D)
        assertEquals(List.of("A", "B", "D", "C"), labels(r.visitOrder()));
        assertEquals("PILE", r.structure());
    }

    @Test
    void dfsEvolutionDeLaPile() {
        TraversalResultDto r = GraphTraversal.run(diamond(), TraversalAlgorithm.DFS, 1L);

        assertEquals(List.of(1L), r.steps().get(1).frontier());            // START : [A]
        assertEquals(List.of(1L, 2L), r.steps().get(2).frontier());        // A-B : [A, B]
        assertEquals(List.of(1L, 2L, 4L), r.steps().get(4).frontier());    // B-D : [A, B, D]
        assertEquals(List.of(), last(r).frontier());                       // fin : pile vide
    }

    /* ------------------------------ Résultats communs ------------------------------ */

    @Test
    void toutEstNoirALaFin() {
        for (TraversalAlgorithm algorithm : TraversalAlgorithm.values()) {
            TraversalStepDto end = last(GraphTraversal.run(diamond(), algorithm, 1L));

            assertEquals(StepType.END, end.type());
            assertTrue(end.colors().values().stream().allMatch(c -> c == NodeColor.BLACK));
        }
    }

    @Test
    void compteursSurLeLosange() {
        for (TraversalAlgorithm algorithm : TraversalAlgorithm.values()) {
            TraversalResultDto r = GraphTraversal.run(diamond(), algorithm, 1L);

            assertEquals(4, r.visitedCount());
            assertEquals(4, r.examinedEdgeCount()); // 4 arêtes distinctes
            assertEquals(8, r.checkCount());        // chacune lue depuis ses deux extrémités
            assertEquals(3, last(r).treeEdges().size()); // arbre couvrant : sommets - 1
        }
    }

    @Test
    void sommetsInaccessiblesRestentBlancs() {
        GraphDto g = graph(false, nodes("A", "B", "C"), List.of(edge(1, 2)));
        TraversalResultDto r = GraphTraversal.run(g, TraversalAlgorithm.BFS, 1L);

        assertEquals(List.of("C"), labels(r.unreachable()));
        assertEquals(NodeColor.WHITE, last(r).colors().get(3L));
    }

    @Test
    void grapheOrienteRespecteLeSens() {
        // A -> B et C -> A : depuis A on n'atteint pas C
        GraphDto g = graph(true, nodes("A", "B", "C"), List.of(edge(1, 2), edge(3, 1)));
        TraversalResultDto r = GraphTraversal.run(g, TraversalAlgorithm.DFS, 1L);

        assertEquals(List.of("A", "B"), labels(r.visitOrder()));
        assertEquals(List.of("C"), labels(r.unreachable()));
    }

    @Test
    void unSeulSommet() {
        GraphDto g = graph(false, nodes("A"), List.of());
        TraversalResultDto r = GraphTraversal.run(g, TraversalAlgorithm.BFS, 1L);

        assertEquals(1, r.visitedCount());
        assertEquals(0, r.examinedEdgeCount());
        assertEquals(5, r.steps().size()); // INIT, START, EXPLORE, FINISH, END
    }

    @Test
    void uneCouleurNeReculeJamais() {
        List<NodeColor> rank = List.of(NodeColor.WHITE, NodeColor.GRAY, NodeColor.BLACK);
        for (TraversalAlgorithm algorithm : TraversalAlgorithm.values()) {
            List<TraversalStepDto> steps = GraphTraversal.run(diamond(), algorithm, 1L).steps();
            for (int i = 1; i < steps.size(); i++) {
                for (Long id : steps.get(i).colors().keySet()) {
                    int before = rank.indexOf(steps.get(i - 1).colors().get(id));
                    int after = rank.indexOf(steps.get(i).colors().get(id));
                    assertTrue(after >= before);
                }
            }
        }
    }

    @Test
    void lesEtapesSontFigeesDansLeTemps() {
        // Si les listes n'étaient pas copiées, toutes les étapes montreraient l'état final.
        TraversalResultDto r = GraphTraversal.run(diamond(), TraversalAlgorithm.BFS, 1L);

        assertEquals(1, r.steps().get(1).frontier().size());
        assertEquals(0, r.steps().get(1).visitOrder().size());
    }

    @Test
    void sommetDeDepartInconnu() {
        assertThrows(NodeNotFoundException.class,
                () -> GraphTraversal.run(diamond(), TraversalAlgorithm.BFS, 99L));
    }
}