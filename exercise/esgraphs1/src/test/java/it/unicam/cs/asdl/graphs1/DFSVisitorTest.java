package it.unicam.cs.asdl.graphs1;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di DFS: controllano le proprietà della foresta di visita e dei tempi,
 * non un ordinamento specifico dei vicini. Un HashSet non garantisce
 * un particolare ordine di esplorazione.
 */
class DFSVisitorTest {

    /**
     * Tutti i nodi, anche isolati, devono essere visitati esattamente una volta.
     */
    @Test
    void visitaTutteLeComponentiEAssegnaTempiDistinti() {
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B"), c =
                node(g, "C"), d = node(g, "D");
        node(g, "isolato");
        edge(g, a, b);
        edge(g, b, c);
        edge(g, c, a);
        edge(g, d, d);
        DFSVisitor<String> visitor = new DFSVisitor<>();
        visitor.DFSVisit(g);
        assertEquals(10, visitor.time); // Due eventi per ciascuno dei cinque nodi.
        Set<Integer> times = new HashSet<>();
        int roots = 0;
        for (GraphNode<String> v : g.getNodes()) {
            assertEquals(GraphNode.COLOR_BLACK, v.getColor());
            assertTrue(v.getEnteringTime() > 0);
            assertTrue(v.getEnteringTime() < v.getExitingTime());
            times.add(v.getEnteringTime());
            times.add(v.getExitingTime());
            if (v.getPrevious() == null) roots++;
        }
        assertEquals(10, times.size());
        for (int t = 1; t <= 10; t++) assertTrue(times.contains(t));
        assertEquals(3, roots); // Un albero per {A,B,C}, uno per D, uno isolato.
    }

    /**
     * Il predecessore in DFS definisce un intervallo temporale annidato.
     */
    @Test
    void intervalliDeiPadriContengonoQuelliDeiFigli() {
        AdjacencyMatrixDirectedGraph<String> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B"), c =
                node(g, "C"), d = node(g, "D");
        edge(g, a, b);
        edge(g, b, c);
        edge(g, a, d);
        edge(g, c, a);
        new DFSVisitor<String>().DFSVisit(g);
        int parentEdges = 0;
        for (GraphNode<String> v : g.getNodes()) {
            GraphNode<String> p = v.getPrevious();
            if (p != null) {
                parentEdges++;
                assertTrue(p.getEnteringTime() < v.getEnteringTime());
                assertTrue(v.getExitingTime() < p.getExitingTime());
                assertTrue(g.getAdjacentNodesOf(p).contains(v));
            }
        }
        assertTrue(parentEdges > 0);
    }

    /**
     * Il callback è chiamato dopo il passaggio a nero e dopo il tempo di uscita.
     */
    @Test
    void hookDiFineVisitaENessunDoppioneNeiCicli() {
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B"), c =
                node(g, "C");
        edge(g, a, b);
        edge(g, b, c);
        edge(g, c, a);
        edge(g, a, a);
        List<String> done = new ArrayList<>();
        DFSVisitor<String> visitor = new DFSVisitor<String>() {
            @Override
            public void visitNode(GraphNode<String> node) {
                assertEquals(GraphNode.COLOR_BLACK, node.getColor());
                assertTrue(node.getExitingTime() > node.getEnteringTime());
                done.add(node.getLabel());
            }
        };
        visitor.DFSVisit(g);
        assertEquals(3, done.size());
        assertEquals(new HashSet<>(Arrays.asList("A", "B", "C")), new HashSet<>(done));
    }

    /**
     * Una seconda visita deve azzerare il tempo e i metadati precedenti.
     */
    @Test
    void ripetizioniAzzeranoTempiEPredecessori() {
        AdjacencyMatrixDirectedGraph<String> g =
                new AdjacencyMatrixDirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B");
        edge(g, a, b);
        DFSVisitor<String> visitor = new DFSVisitor<>();
        visitor.DFSVisit(g);
        assertEquals(4, visitor.time);
        assertTrue(g.removeEdge(new GraphEdge<>(a, b, true)));
        visitor.DFSVisit(g);
        assertEquals(4, visitor.time);
        assertEquals(null, a.getPrevious());
        assertEquals(null, b.getPrevious());
    }

    /**
     * Un grafo vuoto non produce eventi ma azzera time.
     */
    @Test
    void grafoVuotoEGrafoNull() {
        DFSVisitor<String> visitor = new DFSVisitor<>();
        visitor.time = 123;
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        visitor.DFSVisit(g);
        assertEquals(0, visitor.time);
        assertThrows(NullPointerException.class, () -> visitor.DFSVisit(null));
    }

    /**
     * Anche con estremi di arco equivalenti bisogna aggiornare i nodi del grafo.
     */
    @Test
    void visitaNodiCanoniciSuAdiacenzeEquivalenti() {
        MapAdjacentListUndirectedGraph<String> g =
                new MapAdjacentListUndirectedGraph<>();
        GraphNode<String> a = node(g, "A"), b = node(g, "B");
        edge(g, new GraphNode<>("A"), new GraphNode<>("B"));
        new DFSVisitor<String>().DFSVisit(g);
        assertEquals(GraphNode.COLOR_BLACK, a.getColor());
        assertEquals(GraphNode.COLOR_BLACK, b.getColor());
        assertTrue(a.getEnteringTime() > 0);
        assertTrue(b.getEnteringTime() > 0);
        // Due nodi collegati costituiscono un solo albero DFS.
        assertTrue((a.getPrevious() == null) != (b.getPrevious() == null));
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
