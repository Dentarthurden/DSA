package it.unicam.cs.asdl.graphs1;

/**
 * Visita in profondità (DFS, Depth-First Search) di un {@link Graph}.
 *
 * <p>La visita esplora <strong>tutto</strong> il grafo: quando termina una
 * componente raggiungibile, riparte da un altro nodo ancora bianco,
 * costruendo così una <em>foresta DFS</em>. In un grafo orientato vengono
 * seguiti solo gli archi uscenti.</p>
 *
 * <p>La DFS registra per ogni nodo il colore, il predecessore nell'albero
 * DFS, il tempo di ingresso e il tempo di uscita. Il contatore {@code time}
 * aumenta esattamente due volte per ogni nodo: alla scoperta e alla
 * conclusione. I tempi sono numeri distinti da 1 a {@code 2 * nodeCount()}.
 * Per ogni nodo vale {@code enteringTime < exitingTime}.</p>
 *
 * <p>Il metodo {@link #visitNode} è un hook ridefinibile e viene invocato
 * <strong>alla conclusione</strong> di ciascun nodo, dopo averne registrato
 * il tempo di uscita. L'ordine relativo dei nodi dipende dagli insiemi di
 * adiacenza e non è prefissato.</p>
 *
 * @param <L> tipo delle etichette dei nodi
 */
public class DFSVisitor<L> {

    /**
     * Costruisce un visitatore senza stato di visita iniziale.
     */
    public DFSVisitor() {
    }

    /**
     * Tempo logico della visita; è azzerato all'inizio di ogni DFS.
     * L'accesso {@code protected} permette ai test o alle sottoclassi di
     * ispezionare il risultato senza dipendere da dettagli implementativi.
     */
    protected int time;

    /**
     * Esegue una visita in profondità completa del grafo, anche se disconnesso.
     *
     * <p>Inizializzare tutti i nodi con colore bianco, predecessore null e
     * tempi di ingresso/uscita -1; azzerare il contatore {@code time}.
     * Avviare {@link #recDFS(Graph, GraphNode)} da ogni nodo rimasto bianco,
     * ottenendo una foresta DFS.</p>
     *
     * @param g grafo da visitare
     * @throws NullPointerException se {@code g} è null
     */
    public void DFSVisit(Graph<L> g) {
        if(g == null) throw new NullPointerException("Grafo null");
        this.time = 0;
        for(GraphNode<L> node : g.getNodes()){
            node.setColor(GraphNode.COLOR_WHITE);
            node.setPrevious(null);
            node.setEnteringTime(-1);
            node.setExitingTime(-1);
        }
        for(GraphNode<L> node : g.getNodes()){
            if(node.getColor() == GraphNode.COLOR_WHITE){
                this.recDFS(g, node);
            }
        }
    }

    /**
     * Visita ricorsivamente il sottoalbero DFS radicato in {@code u}.
     *
     * <p>Quando si scopre {@code u}: colorarlo grigio, incrementare il
     * tempo e assegnare {@code enteringTime}. Visitare ricorsivamente solo
     * gli adiacenti bianchi, dopo averne impostato {@code previous = u}.
      * Dopo il ritorno di tutte le chiamate: colorare {@code u} di nero,
     * incrementare il tempo, assegnare {@code exitingTime} e richiamare
     * {@link #visitNode(GraphNode)}. Non chiamare il callback alla scoperta.</p>
     *
     * <p>I nodi adiacenti potrebbero essere rappresentati da istanze
     * equivalenti agli oggetti del grafo: aggiornare i metadati sui nodi
     * effettivamente memorizzati, usando la loro etichetta.</p>
     *
     * @param g grafo da esplorare
     * @param u nodo bianco di partenza, appartenente al grafo
     */
    protected void recDFS(Graph<L> g, GraphNode<L> u) {
        // 1. Scoperta di u: grigio, time++, enteringTime.
        // 2. Per ogni adiacente bianco: precedente = u; visita ricorsiva.
        // 3. Completamento di u: nero, time++, exitingTime e visitNode(u).
        // Attenzione ai cappi, ai cicli e alle istanze equivalenti di GraphNode.
        u.setColor(GraphNode.COLOR_GREY);
        u.setEnteringTime(++this.time);
        for(GraphNode<L> node : g.getAdjacentNodesOf(u)){
            if(node.getColor() == GraphNode.COLOR_WHITE){
                node.setPrevious(u);
                this.recDFS(g, node);
            }
        }
        u.setColor(GraphNode.COLOR_BLACK);
        u.setExitingTime(++this.time);
        this.visitNode(u);
    }

    /**
     * Hook chiamato una volta per ogni nodo del grafo, quando passa
     * da grigio a nero, <strong>dopo</strong> l'assegnazione del tempo di
     * uscita. Una sottoclasse può usarlo per elaborare il nodo completato.
     * L'implementazione di base non esegue azioni.
     *
     * @param node nodo di cui si è conclusa la visita
     */
    public void visitNode(GraphNode<L> node) {
        // Hook intenzionalmente vuoto: il comportamento si personalizza tramite override.
    }
}
