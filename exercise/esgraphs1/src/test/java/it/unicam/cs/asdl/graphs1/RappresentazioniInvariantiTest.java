package it.unicam.cs.asdl.graphs1;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di regressione più articolati: confrontano il grafo con un modello semplice.
 */
class RappresentazioniInvariantiTest {
    /**
     * Un cappio è un singolo arco, ma il vertice è adiacente a sé stesso.
     */
    @Test
    void cappioNonOrientatoECopieDifensive() {
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        GraphNode<String> a = new GraphNode<>("a");
        g.addNode(a);
        assertTrue(g.addEdge(new GraphEdge<>(a, a, false, 4)));
        assertEquals(1, g.edgeCount());
        assertEquals(Collections.singleton(a), g.getAdjacentNodesOf(a));
        g.getNodes().clear();
        assertEquals(1, g.nodeCount());
        g.getEdgesOf(a).clear();
        assertEquals(1, g.edgeCount());
    }

    /**
     * Testare una sequenza di aggiunte/rimozioni e confrontare con un oracle HashSet di coppie orientate.
     */
    @Test
    void matriceCasualeModificheECambiDiIndice() {
        AdjacencyMatrixDirectedGraph<Integer> g =
                new AdjacencyMatrixDirectedGraph<>();
        int n = 12;
        List<GraphNode<Integer>> v = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            v.add(new GraphNode<>(i));
            assertTrue(g.addNode(v.get(i)));
        }
        Set<String> oracle = new HashSet<>();
        Random random = new Random(20261216L);
        for (int step = 0; step < 500; step++) {
            int a = random.nextInt(n), b = random.nextInt(n);
            GraphEdge<Integer> edge =
                    new GraphEdge<>(v.get(a), v.get(b), true, 1.0);
            String key = a + ":" + b;
            if (random.nextBoolean())
                assertEquals(oracle.add(key), g.addEdge(edge));
            else assertEquals(oracle.remove(key), g.removeEdge(edge));
            assertEquals(oracle.size(), g.edgeCount());
            assertEquals(oracle.contains(key), g.containsEdge(edge));
        }
        // Eliminare il nodo 5 e verificare che nessun arco abbia un estremo 5.
        assertTrue(g.removeNode(v.get(5)));
        for (GraphEdge<Integer> e : g.getEdges()) {
            assertFalse(e.getNode1().equals(v.get(5)));
            assertFalse(e.getNode2().equals(v.get(5)));
        }
        assertEquals(11, g.nodeCount());
        assertEquals(5, g.getNodeIndexOf(6));
        assertEquals(v.get(6), g.getNodeAtIndex(5));
    }

    /**
     * Arco bidirezionale solo quando sono presenti entrambe le celle.
     */
    @Test
    void direzioneEPredecessori() {
        AdjacencyMatrixDirectedGraph<String> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<String> a = new GraphNode<>("a"), b = new GraphNode<>("b"),
                c = new GraphNode<>("c");
        for (GraphNode<String> v : Arrays.asList(a, b, c)) g.addNode(v);
        g.addEdge(new GraphEdge<>(a, b, true, 1));
        g.addEdge(new GraphEdge<>(c, b, true, 2));
        assertEquals(new HashSet<>(Arrays.asList(a, c)), g.getPredecessorNodesOf(b));
        assertEquals(Collections.emptySet(), g.getAdjacentNodesOf(b));
        assertEquals(2, g.getIngoingEdgesOf(b).size());
        assertEquals(2, g.getDegreeOf(b));
        assertFalse(g.containsEdge(new GraphEdge<>(b, a, true)));
    }
}
