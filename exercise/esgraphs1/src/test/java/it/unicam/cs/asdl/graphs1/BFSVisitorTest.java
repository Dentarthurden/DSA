package it.unicam.cs.asdl.graphs1;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test della BFS: oltre a raggiungibilità e distanze, verifichiamo la
 * <em>semantica dei metadati</em> dei nodi e il callback a fine elaborazione.
 * Non imponiamo un ordine tra vicini dello stesso livello: un HashSet
 * può iterare in ordini diversi tra esecuzioni.
 */
class BFSVisitorTest {

    /**
     * In un cammino semplice la distanza cresce di un arco alla volta.
     */
    @Test
    void distanzeEPredecessoriSuGrafoNonOrientato() {
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B");
        GraphNode<String> c = node(g, "C"), d = node(g, "D"), isolated =
                node(g, "X");
        edge(g, a, b);
        edge(g, b, c);
        edge(g, c, d);

        new BFSVisitor<String>().BFSVisit(g, a);
        assertEquals(0, a.getIntegerDistance());
        assertEquals(1, b.getIntegerDistance());
        assertEquals(2, c.getIntegerDistance());
        assertEquals(3, d.getIntegerDistance());
        assertEquals(null, a.getPrevious());
        assertEquals(a, b.getPrevious());
        assertEquals(b, c.getPrevious());
        assertEquals(c, d.getPrevious());
        assertEquals(GraphNode.COLOR_BLACK, d.getColor());
        // Un nodo isolato non deve ricevere distanze o predecessori fittizi.
        assertEquals(-1, isolated.getIntegerDistance());
        assertEquals(null, isolated.getPrevious());
        assertEquals(GraphNode.COLOR_WHITE, isolated.getColor());
    }

    /**
     * Su un grafo diretto la BFS non deve percorrere un arco al contrario.
     */
    @Test
    void rispettaDirezioneDegliArchi() {
        AdjacencyMatrixDirectedGraph<String> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B");
        GraphNode<String> c = node(g, "C"), d = node(g, "D");
        edge(g, a, b);
        edge(g, c, a);
        edge(g, b, d);

        new BFSVisitor<String>().BFSVisit(g, a);
        assertEquals(0, a.getIntegerDistance());
        assertEquals(1, b.getIntegerDistance());
        assertEquals(2, d.getIntegerDistance());
        assertEquals(-1, c.getIntegerDistance());
        assertEquals(GraphNode.COLOR_WHITE, c.getColor());
    }

    /**
     * Il nodo deve essere nero prima del callback, chiamato una volta sola.
     */
    @Test
    void callbackUnaVoltaPerNodoRaggiungibile() {
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B");
        GraphNode<String> c = node(g, "C");
        node(g, "X");
        edge(g, a, b);
        edge(g, b, c);
        edge(g, c, a);
        edge(g, c, c);

        List<String> completed = new ArrayList<>();
        BFSVisitor<String> visitor = new BFSVisitor<String>() {
            @Override
            public void visitNode(GraphNode<String> n) {
                assertEquals(GraphNode.COLOR_BLACK, n.getColor());
                assertTrue(n.getIntegerDistance() >= 0);
                completed.add(n.getLabel());
            }
        };
        visitor.BFSVisit(g, a);
        assertEquals(3, completed.size());
        assertEquals(new HashSet<>(Arrays.asList("A", "B", "C")), new HashSet<>(completed));
    }

    /**
     * Ogni visita deve reimpostare i metadati lasciati dalla precedente.
     */
    @Test
    void esecuzioniSuccessiveRipartonoDaZero() {
        AdjacencyMatrixDirectedGraph<String> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B"), c =
                node(g, "C");
        edge(g, a, b);
        edge(g, b, c);
        BFSVisitor<String> visitor = new BFSVisitor<>();
        visitor.BFSVisit(g, a);
        assertEquals(2, c.getIntegerDistance());
        visitor.BFSVisit(g, c); // C non ha archi uscenti.
        assertEquals(0, c.getIntegerDistance());
        assertEquals(null, c.getPrevious());
        assertEquals(-1, b.getIntegerDistance());
        assertEquals(GraphNode.COLOR_WHITE, a.getColor());
    }

    /**
     * La sorgente può essere equivalente a quella nel grafo ma non identica.
     */
    @Test
    void usaIstanzeCanonicheDeiNodi() {
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B");
        // Anche gli estremi dell'arco sono istanze equivalenti ma diverse.
        edge(g, new GraphNode<>("A"), new GraphNode<>("B"));
        new BFSVisitor<String>().BFSVisit(g, new GraphNode<>("A"));
        assertEquals(0, a.getIntegerDistance());
        assertEquals(1, b.getIntegerDistance());
        assertEquals(a, b.getPrevious());
        assertEquals(GraphNode.COLOR_BLACK, b.getColor());
    }

    /**
     * Nodi mancanti e riferimenti null vanno rifiutati esplicitamente.
     */
    @Test
    void controllaParametri() {
        BFSVisitor<String> visitor = new BFSVisitor<>();
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        assertThrows(NullPointerException.class, () -> visitor.BFSVisit(null, new GraphNode<>("A")));
        assertThrows(NullPointerException.class, () -> visitor.BFSVisit(g, null));
        assertThrows(IllegalArgumentException.class, () -> visitor.BFSVisit(g, new GraphNode<>("assente")));
    }

    /**
     * Distanza in archi: il peso associato a un arco non influisce sulla BFS.
     */
    @Test
    void ignoraIlPesoEDistingueDaDijkstra() {
        AdjacencyMatrixDirectedGraph<String> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B"), c =
                node(g, "C");
        g.addEdge(new GraphEdge<>(a, b, true, 100));
        g.addEdge(new GraphEdge<>(a, c, true, 1));
        g.addEdge(new GraphEdge<>(c, b, true, 1));
        new BFSVisitor<String>().BFSVisit(g, a);
        assertEquals(1, b.getIntegerDistance()); // Un arco da A, non costo 100.
        assertEquals(a, b.getPrevious());
    }

    private static GraphNode<String> node(Graph<String> g, String s) {
        GraphNode<String> n = new GraphNode<>(s);
        assertTrue(g.addNode(n));
        return n;
    }

    private static void edge(Graph<String> g, GraphNode<String> a, GraphNode<String> b) {
        assertTrue(g.addEdge(new GraphEdge<>(a, b, g.isDirected())));
    }
}
