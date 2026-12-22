package it.unicam.cs.asdl.graphs1;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return false;
    }

    /**
     * Rimuove un nodo e tutti gli archi entranti/uscenti, compreso un cappio
     * eventuale, contandolo una sola volta. Gli indici dei nodi successivi
     * cambiano: non conservare gli indici dopo una rimozione.
     */
    @Override
    public boolean removeNode(GraphNode<L> node) {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return false;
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
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return null;
    }

    /**
     * Restituisce l'indice corrente di un'etichetta, segnalando con IllegalArgumentException un'etichetta assente.
     */
    @Override
    public int getNodeIndexOf(L label) {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return -1;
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
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return null;
    }

    /**
     * Restituisce i predecessori con archi entranti (scansione di colonna).
     */
    @Override
    public Set<GraphNode<L>> getPredecessorNodesOf(GraphNode<L> node) {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return null;
    }

    /**
     * Un arco orientato {@code (u,v)} si trova nella cella {@code [u][v]}.
     * L'uguaglianza degli archi ignora il peso: un duplicato non sovrascrive
     * il peso dell'arco già esistente.
     */
    @Override
    public boolean addEdge(GraphEdge<L> edge) {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return false;
    }

    /**
     * Rimuove solo la cella orientata richiesta, senza toccare quella opposta.
     */
    @Override
    public boolean removeEdge(GraphEdge<L> edge) {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return false;
    }

    /**
     * Cerca una coppia ordinata di estremi nella matrice.
     */
    @Override
    public boolean containsEdge(GraphEdge<L> edge) {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return false;
    }

    /**
     * Restituisce tutte le celle non nulle della matrice.
     */
    @Override
    public Set<GraphEdge<L>> getEdges() {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return null;
    }

    /**
     * Archi uscenti dal nodo: scansione della sua riga.
     */
    @Override
    public Set<GraphEdge<L>> getEdgesOf(GraphNode<L> node) {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return null;
    }

    /**
     * Archi entranti nel nodo: scansione della sua colonna.
     */
    @Override
    public Set<GraphEdge<L>> getIngoingEdgesOf(GraphNode<L> node) {
        // TODO: seguire il contratto e le invarianti della Javadoc.
        // I metodi ancora incompleti possono far fallire i test di questa parte.
        return null;
    }
}
