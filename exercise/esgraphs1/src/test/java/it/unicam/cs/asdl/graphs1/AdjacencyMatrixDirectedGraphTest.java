package it.unicam.cs.asdl.graphs1;

import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test dei contratti della matrice diretta: un arco A->B non implica B->A.
 */
class AdjacencyMatrixDirectedGraphTest {
    @Test
    void archiOrientatiEPesi() {
        AdjacencyMatrixDirectedGraph<String> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<String> a = new GraphNode<>("a"), b = new GraphNode<>("b");
        assertTrue(g.addNode(a));
        assertTrue(g.addNode(b));
        assertFalse(g.addNode(new GraphNode<>("a")));
        GraphEdge<String> ab = new GraphEdge<>(a, b, true, 2.5);
        assertTrue(g.addEdge(ab));
        assertFalse(g.addEdge(new GraphEdge<>(a, b, true, 8)));
        assertEquals(1, g.edgeCount());
        assertEquals(2.5, g.getEdgesOf(a).iterator().next()
                .getWeight(), 1e-10);
        assertTrue(g.containsEdge(ab));
        assertFalse(g.containsEdge(new GraphEdge<>(b, a, true)));
        assertEquals(Collections.singleton(b), g.getAdjacentNodesOf(a));
        assertEquals(Collections.singleton(a), g.getPredecessorNodesOf(b));
        assertEquals(1, g.getDegreeOf(a));
        assertThrows(IllegalArgumentException.class, () -> g.addEdge(new GraphEdge<>(a, b, false)));
    }

    /**
     * Rimuovere un nodo deve eliminare riga, colonna e archi una sola volta, anche i cappi.
     */
    @Test
    void cancellazioneNodoEIndici() {
        AdjacencyMatrixDirectedGraph<Integer> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<Integer> a = new GraphNode<>(1), b = new GraphNode<>(2), c =
                new GraphNode<>(3);
        g.addNode(a);
        g.addNode(b);
        g.addNode(c);
        g.addEdge(new GraphEdge<>(a, b, true, 1));
        g.addEdge(new GraphEdge<>(b, c, true, 2));
        g.addEdge(new GraphEdge<>(b, b, true, 3));
        g.addEdge(new GraphEdge<>(c, a, true, 4));
        assertEquals(4, g.edgeCount());
        assertTrue(g.removeNode(b));
        assertEquals(2, g.nodeCount());
        assertEquals(1, g.edgeCount());
        assertEquals(1, g.getNodeIndexOf(3));
        assertEquals(c, g.getNodeAtIndex(1));
        assertFalse(g.removeNode(b));
        assertTrue(g.removeEdge(new GraphEdge<>(c, a, true)));
        assertEquals(0, g.edgeCount());
        g.clear();
        assertTrue(g.isEmpty());
    }

    /**
     * La presenza dell'arco non è rappresentata dal suo peso (NaN indica arco non pesato).
     */
    @Test
    void arcoNonPesatoEControlli() {
        AdjacencyMatrixDirectedGraph<String> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<String> a = new GraphNode<>("a"), b = new GraphNode<>("b");
        g.addNode(a);
        g.addNode(b);
        GraphEdge<String> e = new GraphEdge<>(a, b, true);
        assertTrue(g.addEdge(e));
        assertTrue(g.containsEdge(e));
        assertFalse(g.getEdgesOf(a).iterator().next().hasWeight());
        assertThrows(NullPointerException.class, () -> g.addNode(null));
        assertThrows(IllegalArgumentException.class, () -> g.addEdge(new GraphEdge<>(a, new GraphNode<>("c"), true)));
    }
}
