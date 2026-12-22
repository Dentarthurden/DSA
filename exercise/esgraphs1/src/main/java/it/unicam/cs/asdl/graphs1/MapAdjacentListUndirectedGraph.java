/**
 *
 */
package it.unicam.cs.asdl.graphs1;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Implementazione della classe astratta {@code Graph<L>} che realizza un grafo
 * non orientato. Per la rappresentazione viene usata una variante della
 * rappresentazione a liste di adiacenza. A differenza della rappresentazione
 * standard si usano strutture dati più efficienti per quanto riguarda la
 * complessità in tempo della ricerca se un nodo è presente (pseudocostante, con
 * tabella hash) e se un arco è presente (pseudocostante, con tabella hash). Lo
 * spazio occupato per la rappresentazione risultà tuttavia più grande di quello
 * che servirebbe con la rappresentazione standard.
 *
 * Le liste di adiacenza sono rappresentate con una mappa (implementata con
 * tabelle hash) che associa ad ogni nodo del grafo i nodi adiacenti. In questo
 * modo il dominio delle chiavi della mappa è il set dei nodi, su cui è
 * possibile chiamare il metodo contains per testare la presenza o meno di un
 * nodo. Ad ogni chiave della mappa, cioè ad ogni nodo del grafo, non è
 * associata una lista concatenata dei nodi collegati, ma un set di oggetti
 * della classe {@code GraphEdge<L>} che rappresentano gli archi connessi al nodo: in
 * questo modo la rappresentazione riesce a contenere anche l'eventuale peso
 * dell'arco (memorizzato nell'oggetto della classe {@code GraphEdge<L>}). Per
 * controllare se un arco è presente basta richiamare il metodo contains in
 * questo set. I test di presenza si basano sui metodi equals ridefiniti per
 * nodi e archi nelle classi {@code GraphNode<L>} e {@code GraphEdge<L>}.
 *
 * Questa implementazione lascia non supportate le operazioni di rimozione di nodi e archi e le
 * operazioni indicizzate di ricerca di nodi e archi.
 *
 * @author Materiale didattico ASDL
 *
 * @param <L>
 *                etichette dei nodi del grafo
 */
public class MapAdjacentListUndirectedGraph<L> extends Graph<L> {

    /*
     * Le liste di adiacenza sono rappresentate con una mappa. Ogni nodo viene
     * associato con l'insieme degli archi uscenti. Nel caso in cui un nodo non
     * abbia archi uscenti è associato con un insieme vuoto.
     */
    private final Map<GraphNode<L>, Set<GraphEdge<L>>> adjacentLists;
    private int nodeCount;
    private int edgeCount;

    /**
     * Crea un grafo vuoto.
     */
    public MapAdjacentListUndirectedGraph() {
        // Inizializza la mappa con la mappa vuota
        this.adjacentLists = new HashMap<GraphNode<L>, Set<GraphEdge<L>>>();
    }

    /** Numero di nodi: coincide con il numero delle chiavi nella mappa. */
    @Override
    public int nodeCount() {
        return this.nodeCount;
    }

    /** Numero di archi distinti: un arco non orientato va contato una sola volta, anche se compare in due insiemi. */
    @Override
    public int edgeCount() {
        return this.edgeCount;
    }

    @Override
    public void clear() {
        this.nodeCount = 0;
        this.edgeCount = 0;
        this.adjacentLists.clear();
    }

    @Override
    public boolean isDirected() {
        // Questa classe implementa grafi non orientati
        return false;
    }

    /** Restituire una copia difensiva: modificare il risultato non deve eliminare chiavi dalla mappa. */
    @Override
    public Set<GraphNode<L>> getNodes() {
        return new HashSet<>(this.adjacentLists.keySet());
    }

    /** Un nodo isolato va inserito con insieme di archi inizialmente vuoto. */
    @Override
    public boolean addNode(GraphNode<L> node) {
        if(node == null) throw new NullPointerException("Nodo nullo");
        if(this.containsNode(node)) return false;
        this.adjacentLists.put(node, new HashSet<>());
        this.nodeCount++;
        return true;
    }

    @Override
    public boolean removeNode(GraphNode<L> node) {
        if (node == null)
            throw new NullPointerException(
                    "Tentativo di rimuovere un nodo null");
        throw new UnsupportedOperationException(
                "Rimozione dei nodi non supportata");
    }

    /** Confrontare nodi tramite equals/hashCode, non tramite identità con ==. */
    @Override
    public boolean containsNode(GraphNode<L> node) {
        if(node == null) throw new NullPointerException("Nodo null");
        return this.adjacentLists.containsKey(node);
    }

    /** Cercare una etichetta e restituire il nodo memorizzato; non crearne uno nuovo. */
    @Override
    public GraphNode<L> getNodeOf(L label) {
        if(label == null) throw new NullPointerException("Label null");
        for(GraphNode<L> node : this.getNodes()){
            if(node.getLabel().equals(label)) return node;
        }
        return null;
    }

    @Override
    public int getNodeIndexOf(L label) {
        if (label == null)
            throw new NullPointerException(
                    "Tentativo di ricercare un nodo con etichetta null");
        throw new UnsupportedOperationException(
                "Ricerca dei nodi con indice non supportata");
    }

    @Override
    public GraphNode<L> getNodeAtIndex(int i) {
        throw new UnsupportedOperationException(
                "Ricerca dei nodi con indice non supportata");
    }

    /** Gli archi sono non orientati: per ogni arco individuare l’altro estremo; un cappio rende il nodo adiacente a sé. */
    @Override
    public Set<GraphNode<L>> getAdjacentNodesOf(GraphNode<L> node) {
        if(node == null) throw new NullPointerException("Nodo null");
        if(!this.containsNode(node)) throw new IllegalArgumentException("Nodo non valido");
        Set<GraphNode<L>> res = new HashSet<>();
        for(GraphEdge<L> edge : this.adjacentLists.get(node)){
            if(edge.getNode1().equals(node)){
                res.add(edge.getNode2());
            }else{
                res.add(edge.getNode1());
            }
        }
        return res;
    }

    /** Operazione non applicabile a un grafo non orientato. */
    @Override
    public Set<GraphNode<L>> getPredecessorNodesOf(GraphNode<L> node) {
        throw new UnsupportedOperationException(
                "Nodi predecessori non definiti per grafi non orientati");
    }

    /** Unire gli insiemi dei bucket evitando il doppio conteggio degli archi. */
    @Override
    public Set<GraphEdge<L>> getEdges() {
        Set<GraphEdge<L>> res = new HashSet<>();
        for(Map.Entry<GraphNode<L>, Set<GraphEdge<L>>> entry : this.adjacentLists.entrySet()){
            res.addAll(entry.getValue());
        }
        return res;
    }

    /** Controllare orientamento ed estremi prima di inserire lo stesso arco in entrambi i bucket. */
    @Override
    public boolean addEdge(GraphEdge<L> edge) {
        if(edge == null) throw new NullPointerException("Arco null");
        if(!this.containsNode(edge.getNode1()) || !this.containsNode(edge.getNode2()) || edge.isDirected())
            throw new IllegalArgumentException("Arco non valido");
        //i test creano nuove istanze di GraphNode<L> quando creano l'arco
        //bisogna quindi preservare i puntatori corretti, che non sono quelli contenuti in edge
        GraphNode<L> first = this.getNodeOf(edge.getNode1().getLabel());
        GraphNode<L> second = this.getNodeOf(edge.getNode2().getLabel());
        GraphEdge<L> correctEdge = new GraphEdge<>(first, second, edge.isDirected(), edge.getWeight());
        boolean res = this.adjacentLists.get(edge.getNode1()).add(correctEdge) | this.adjacentLists.get(edge.getNode2()).add(correctEdge);
        if(res) this.edgeCount++;
        return res;
    }

    @Override
    public boolean removeEdge(GraphEdge<L> edge) {
        throw new UnsupportedOperationException(
                "Rimozione degli archi non supportata");
    }

    /** L’uguaglianza degli archi non dipende dal peso e ignora l’ordine degli estremi. */
    @Override
    public boolean containsEdge(GraphEdge<L> edge) {
        if(edge == null) throw new NullPointerException("Arco nullo");
        if(!this.containsNode(edge.getNode1()) || !this.containsNode(edge.getNode2()))
            throw new IllegalArgumentException("Arco non valido");
        for(GraphEdge<L> ed : this.getEdgesOf(edge.getNode1())){
            if(ed.equals(edge)) return true;
        }
        return false;
    }

    /** Restituire una copia difensiva degli archi incidenti. */
    @Override
    public Set<GraphEdge<L>> getEdgesOf(GraphNode<L> node) {
        if(node == null) throw new NullPointerException("Nodo null");
        if(!this.containsNode(node)) throw new IllegalArgumentException("Nodo non valido");
        return new HashSet<>(this.adjacentLists.get(node));
    }

    @Override
    public Set<GraphEdge<L>> getIngoingEdgesOf(GraphNode<L> node) {
        throw new UnsupportedOperationException(
                "Archi entranti non significativi in un grafo non orientato");
    }
}
