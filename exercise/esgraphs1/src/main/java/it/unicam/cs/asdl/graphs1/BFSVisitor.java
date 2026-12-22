package it.unicam.cs.asdl.graphs1;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Visita in ampiezza (BFS, Breadth-First Search) di un {@link Graph}.
 *
 * <p>La BFS parte da un nodo sorgente e visita soltanto i nodi da esso
 * raggiungibili. Su un grafo non orientato percorre gli archi in entrambi i
 * versi; su un grafo orientato segue esclusivamente gli archi uscenti,
 * attraverso {@link Graph#getAdjacentNodesOf(GraphNode)}.</p>
 *
 * <p>La visita usa i metadati <em>mutabili</em> dei {@link GraphNode} già
 * memorizzati nel grafo: {@code color}, {@code integerDistance} e
 * {@code previous}. Non modifica nodi, archi o etichette del grafo.
 * Non tiene conto dei pesi degli archi: la distanza è il numero minimo di
 * archi percorsi, non la somma dei pesi (per questo si studierà Dijkstra).</p>
 *
 * <p>La coda contiene i nodi scoperti (grigi) ma non ancora completati;
 * ogni nodo entra nella coda una sola volta. Il metodo {@link #visitNode}
 * viene chiamato <strong>alla fine</strong> dell'elaborazione di un nodo,
 * quando questo passa da grigio a nero. L'ordine di visita può dipendere
 * dall'ordine di iterazione degli insiemi delle adiacenze.</p>
 *
 * @param <L> tipo delle etichette dei nodi
 */
public class BFSVisitor<L> {

    /**
     * Costruisce un visitatore senza stato di visita iniziale.
     */
    public BFSVisitor() {
    }

    /**
     * Esegue una BFS a partire dalla sorgente.
     *
     * <p>Prima della visita inizializzare <strong>tutti</strong> i nodi a
     * bianco, distanza -1 e predecessore null. Poi colorare di grigio la
     * sorgente e assegnarle distanza 0. I nodi irraggiungibili rimangono
     * bianchi, con distanza -1 e predecessore null.</p>
     *
     * <p>Per un nodo raggiunto da un arco uscente, la prima scoperta fissa
     * il predecessore e una distanza pari a quella del nodo corrente più 1.
     * Un nodo già grigio o nero non deve essere reinserito in coda.</p>
     *
     * <p>Attenzione: due oggetti {@code GraphNode} possono essere uguali
     * perché hanno la stessa etichetta, pur essendo istanze distinte.
     * I metadati vanno aggiornati sui nodi <em>memorizzati nel grafo</em>,
     * non su un eventuale oggetto equivalente fornito dal chiamante.</p>
     *
     * @param g      grafo su cui eseguire la visita
     * @param source sorgente, presente nel grafo (anche per equivalenza di etichetta)
     * @throws NullPointerException     se {@code g} o {@code source} è null
     * @throws IllegalArgumentException se la sorgente non appartiene al grafo
     */
    public void BFSVisit(Graph<L> g, GraphNode<L> source) {
        // 1. Validare grafo e sorgente, recuperando il nodo canonico nel grafo.
        // 2. Inizializzare colori, distanze intere e predecessori di tutti i nodi.
        // 3. Scoprire la sorgente (grigio, distanza 0), quindi accodarla.
        // 4. Estrarre i nodi in FIFO; scoprire e accodare solo i vicini bianchi.
        // 5. Alla fine dell'elaborazione: colore nero e visitNode(nodo).
        // Non ordinare arbitrariamente i vicini: i test non impongono
        // un particolare ordine tra nodi dello stesso livello.
        if(g == null) throw new NullPointerException("Grafo null");
        if(source == null) throw new NullPointerException("Nodo null");
        if(!g.containsNode(source)) throw new IllegalArgumentException("Nodo non valido");
        for(GraphNode<L> node : g.getNodes()){
            node.setColor(GraphNode.COLOR_WHITE);
            node.setIntegerDistance(-1);
            node.setPrevious(null);
        }
        Deque<GraphNode<L>> queue = new ArrayDeque<>();
        GraphNode<L> sourceNode = g.getNodeOf(source.getLabel());
        sourceNode.setIntegerDistance(0);
        queue.addLast(sourceNode);
        int dist = 0;
        while(!queue.isEmpty()){
            GraphNode<L> node = queue.removeFirst();
            for(GraphNode<L> neighbor : g.getAdjacentNodesOf(node)){
                if(neighbor.getColor() == GraphNode.COLOR_WHITE){
                    neighbor.setColor(GraphNode.COLOR_GREY);
                    neighbor.setIntegerDistance(dist + 1);
                    neighbor.setPrevious(node);
                    queue.addLast(neighbor);
                }
            }
            dist++;
            node.setColor(GraphNode.COLOR_BLACK);
            this.visitNode(node);
        }
    }

    /**
     * Punto di estensione della visita: invocato una volta per ogni nodo
     * raggiungibile, <strong>dopo</strong> che sono stati esaminati tutti i
     * suoi vicini e il suo colore è diventato nero.
     *
     * <p>L'implementazione di base non esegue azioni. Una sottoclasse può
     * ridefinire il metodo, per esempio per registrare i nodi visitati.
     * Non modificare la struttura del grafo durante una visita.</p>
     *
     * @param node nodo di cui si è completata l'elaborazione
     */
    public void visitNode(GraphNode<L> node) {
        // Hook intenzionalmente vuoto: il comportamento si personalizza tramite override.
    }
}
