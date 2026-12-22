package it.unicam.cs.asdl.graphs1;

import java.util.*;

/**
 * Grafo <b>orientato</b> con matrice di adiacenza.
 *
 * <p>La lista {@code nodes} stabilisce una corrispondenza tra indici
 * {@code 0..n-1} e nodi; la cella {@code matrix[i][j]} contiene l'arco
 * orientato da {@code nodes[i]} a {@code nodes[j]}, o {@code null} quando
 * l'arco non esiste. Non usare {@code Double.NaN} per rappresentare l'assenza
 * di un arco: un arco esistente può essere non pesato.</p>
 *
 * <p>Invarianti: matrice quadrata di dimensione {@code nodeCount()};
 * etichette dei nodi distinte; una sola istanza di arco per coppia ordinata;
 * cancellare un nodo richiede di eliminare riga e colonna e di aggiornare gli
 * indici. Le ricerche in una riga costano O(n), l'accesso a una cella O(1).</p>
 *
 * @param <L> tipo delle etichette dei nodi
 */
public class AdjacencyMatrixDirectedGraph<L> extends Graph<L> {
    /**
     * L'ordine della lista assegna gli indici dei nodi nella matrice.
     */
    private final List<GraphNode<L>> nodes = new ArrayList<>();
    /**
     * Una cella nulla significa arco assente.
     */
    private final List<List<GraphEdge<L>>> matrix = new ArrayList<>();
    private int edges = 0;

    /**
     * Costruisce un grafo orientato vuoto.
     */
    public AdjacencyMatrixDirectedGraph() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int nodeCount() {
        return nodes.size();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int edgeCount() {
        return edges;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isDirected() {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        nodes.clear();
        matrix.clear();
        edges = 0;
    }

    /**
     * Restituisce una copia dell'insieme dei nodi, non un accesso modificabile
     * alle strutture interne. L'uguaglianza dei nodi si basa sulle etichette.
     */
    @Override
    public Set<GraphNode<L>> getNodes() {
        return new HashSet<>(nodes);
    }

    /**
     * Inserisce un nodo e amplia matrice aggiungendo una colonna a ogni riga
     * esistente e una nuova riga di {@code n+1} celle nulle.
     */
    @Override
    public boolean addNode(GraphNode<L> node) {
        if (node == null) throw new NullPointerException("Nodo null");
        if (this.containsNode(node)) return false;
        this.nodes.add(node);
        for(List<GraphEdge<L>> cols : this.matrix){
            cols.add(null);
        }
        this.matrix.add(new ArrayList<>());
        for(int i = 0; i < this.nodeCount(); i++){
            this.matrix.get(this.nodeCount() - 1).add(null);
        }
        return true;
    }

    /**
     * Rimuove un nodo e tutti gli archi entranti/uscenti, compreso un cappio
     * eventuale, contandolo una sola volta. Gli indici dei nodi successivi
     * cambiano: non conservare gli indici dopo una rimozione.
     */
    @Override
    public boolean removeNode(GraphNode<L> node) {
        if(node == null) throw new NullPointerException("Nodo null");
        if(!this.containsNode(node)) return false;
        int nodeIndex = this.requireIndex(node);
        for(GraphEdge<L> edge : this.getEdgesOf(node)){
            this.removeEdge(edge);
        }
        for(GraphEdge<L> edge : this.getIngoingEdgesOf(node)){
            this.removeEdge(edge);
        }
        for(List<?> cols : this.matrix){
            cols.remove(nodeIndex);
        }
        this.matrix.remove(nodeIndex);
        this.nodes.remove(nodeIndex);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsNode(GraphNode<L> node) {
        if (node == null) throw new NullPointerException("Nodo null");
        return nodes.contains(node);
    }

    /**
     * Restituisce il nodo canonico memorizzato, non una nuova istanza.
     */
    @Override
    public GraphNode<L> getNodeOf(L label) {
        if(label == null) throw new NullPointerException("Label null");
        for(GraphNode<L> node : this.nodes){
            if(node.getLabel().equals(label)) return node;
        }
        return null;
    }

    /**
     * Restituisce l'indice corrente di un'etichetta, segnalando con IllegalArgumentException un'etichetta assente.
     */
    @Override
    public int getNodeIndexOf(L label) {
        return this.requireIndex(this.getNodeOf(label));
    }

    /**
     * Restituisce il nodo associato all'indice corrente.
     */
    @Override
    public GraphNode<L> getNodeAtIndex(int i) {
        return nodes.get(i);
    }

    /**
     * Controlla che il nodo esista e ne restituisce la posizione attuale.
     * Usare questo helper per rendere uniformi i controlli negli altri metodi.
     */
    private int requireIndex(GraphNode<L> node) {
        if (node == null) throw new NullPointerException("Nodo null");
        int i = nodes.indexOf(node);
        if (i < 0) throw new IllegalArgumentException("Nodo non presente");
        return i;
    }

    /**
     * Restituisce i successori raggiunti da archi uscenti (scansione di riga).
     */
    @Override
    public Set<GraphNode<L>> getAdjacentNodesOf(GraphNode<L> node) {
        int nodeIndex = this.requireIndex(node);
        Set<GraphNode<L>> res = new HashSet<>();
        for(GraphEdge<L> edge : this.matrix.get(nodeIndex)){
            if(edge != null){
                res.add(edge.getNode2());
            }
        }
        return res;
    }

    /**
     * Restituisce i predecessori con archi entranti (scansione di colonna).
     */
    @Override
    public Set<GraphNode<L>> getPredecessorNodesOf(GraphNode<L> node) {
        int nodeIndex = this.requireIndex(node);
        Set<GraphNode<L>> res = new HashSet<>();
        for(List<GraphEdge<L>> col : this.matrix){
            if(col.get(nodeIndex) != null){
                res.add(col.get(nodeIndex).getNode1());
            }
        }
        return res;
    }

    /**
     * Un arco orientato {@code (u,v)} si trova nella cella {@code [u][v]}.
     * L'uguaglianza degli archi ignora il peso: un duplicato non sovrascrive
     * il peso dell'arco già esistente.
     */
    @Override
    public boolean addEdge(GraphEdge<L> edge) {
        if(edge == null) throw new NullPointerException("Arco null");
        if(!this.validEdge(edge)) throw new IllegalArgumentException("Arco non valido");
        if(this.containsEdge(edge)) return false;
        int i = this.requireIndex(edge.getNode1());
        int j = this.requireIndex(edge.getNode2());
        GraphEdge<L> correctEdge = new GraphEdge<>(this.getNodeAtIndex(i), this.getNodeAtIndex(j), edge.isDirected(), edge.getWeight());
        this.matrix.get(i).set(j, correctEdge);
        this.edges++;
        return true;
    }

    private boolean validEdge(GraphEdge<L> edge) {
        return this.containsNode(edge.getNode1()) && this.containsNode(edge.getNode2()) && edge.isDirected();
    }

    /**
     * Rimuove solo la cella orientata richiesta, senza toccare quella opposta.
     */
    @Override
    public boolean removeEdge(GraphEdge<L> edge) {
        if(!this.containsEdge(edge)) return false;
        int i = this.requireIndex(edge.getNode1());
        int j = this.requireIndex(edge.getNode2());
        this.matrix.get(i).set(j, null);
        this.edges--;
        return true;
    }

    /**
     * Cerca una coppia ordinata di estremi nella matrice.
     */
    @Override
    public boolean containsEdge(GraphEdge<L> edge) {
        if(edge == null) throw new NullPointerException("Arco null");
        if(!this.validEdge(edge)) throw new IllegalArgumentException("Arco non valido");
        int i = this.requireIndex(edge.getNode1());
        int j = this.requireIndex(edge.getNode2());
        return this.matrix.get(i).get(j) != null;
    }

    /**
     * Restituisce tutte le celle non nulle della matrice.
     */
    @Override
    public Set<GraphEdge<L>> getEdges() {
        Set<GraphEdge<L>> res = new HashSet<>();
        for(List<GraphEdge<L>> col : this.matrix){
            for(GraphEdge<L> edge : col){
                if(edge != null) res.add(edge);
            }
        }
        return res;
    }

    /**
     * Archi uscenti dal nodo: scansione della sua riga.
     */
    @Override
    public Set<GraphEdge<L>> getEdgesOf(GraphNode<L> node) {
        int nodeIndex = this.requireIndex(node);
        Set<GraphEdge<L>> res = new HashSet<>();
        for(GraphEdge<L> edge : this.matrix.get(nodeIndex)){
            if(edge != null) res.add(edge);
        }
        return res;
    }

    /**
     * Archi entranti nel nodo: scansione della sua colonna.
     */
    @Override
    public Set<GraphEdge<L>> getIngoingEdgesOf(GraphNode<L> node) {
        int nodeIndex = this.requireIndex(node);
        Set<GraphEdge<L>> res = new HashSet<>();
        for(List<GraphEdge<L>> col : this.matrix){
            if(col.get(nodeIndex) != null) res.add(col.get(nodeIndex));
        }
        return res;
    }
}
