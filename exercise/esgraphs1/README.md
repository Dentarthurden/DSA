# Graph 1 - Rappresentazione e visite dei grafi (ASDL 2026/2027)

## Obiettivi e percorso didattico

L'esercitazione è organizzata in **quattro classi da completare**, suddivise in due blocchi.

1. **Rappresentazioni:** realizzare due implementazioni della stessa astrazione `Graph<L>`, una con liste di adiacenza e una con matrice di adiacenza. Confrontare le conseguenze della scelta della struttura dati sulle operazioni.
2. **Visite:** implementare gli algoritmi generici di visita **BFS** (*breadth-first search*) e **DFS** (*depth-first search*), che operano su `Graph<L>` e quindi funzionano con **entrambe** le rappresentazioni, senza conoscere come vengono memorizzati gli archi.

Le visite si possono affrontare soltanto dopo aver completato almeno i metodi di gestione dei nodi e delle adiacenze. Non sono richiesti Prim o Dijkstra: saranno trattati separatamente nell'esercitazione `graph-2`.

## Architettura e classi fornite

- **`Graph<L>`** è una classe astratta che definisce il contratto comune: nodi, archi, adiacenze, orientamento, gradi e alcune operazioni opzionali. L'astrazione evita di riscrivere gli algoritmi per ciascuna rappresentazione.
- **`GraphNode<L>`** associa a un'etichetta non nulla i metadati *mutabili* usati dagli algoritmi: `color`, `integerDistance`, `floatingPointDistance`, `previous`, `enteringTime`, `exitingTime`. L'uguaglianza e l'hash del nodo dipendono **soltanto dall'etichetta**: due oggetti `GraphNode` distinti possono rappresentare lo stesso nodo logico.
- **`GraphEdge<L>`** rappresenta un arco, orientato oppure non orientato, eventualmente pesato. Il peso è indipendente dall'uguaglianza degli archi; un arco non pesato è indicato da `Double.NaN`.

Queste tre classi sono fornite **completamente implementate** e sono le stesse utilizzate in `graph-2`, salvo la dichiarazione del package. Gli studenti non devono modificarle.

## Parte A - Grafo non orientato con liste di adiacenza

**Classe:** `MapAdjacentListUndirectedGraph<L>`.

Rappresentazione: `Map<GraphNode<L>, Set<GraphEdge<L>>>`. Ogni arco non orientato è visibile dagli insiemi associati ai **due estremi**, ma conta una sola volta nel numero totale degli archi; un cappio compare una sola volta nel proprio insieme. Un nodo isolato ha un insieme vuoto. Le collezioni esposte non devono rendere modificabile la rappresentazione interna.

**TODO (11 metodi):** `nodeCount`, `edgeCount`, `getNodes`, `addNode`, `containsNode`, `getNodeOf`, `getAdjacentNodesOf`, `getEdges`, `addEdge`, `containsEdge`, `getEdgesOf`.

La rimozione di nodi/archi, gli indici dei nodi e gli archi entranti rimangono **non supportati** in questa rappresentazione, secondo i contratti già forniti.

## Parte B - Grafo orientato con matrice di adiacenza

**Classe:** `AdjacencyMatrixDirectedGraph<L>`.

La lista `nodes` associa un indice a ciascun nodo. La cella `matrix[i][j]` contiene l'arco **uscente da `i` e diretto a `j`**, oppure `null` quando l'arco non esiste. Non usare il valore del peso per determinare la presenza: un arco può essere non pesato. Righe = archi uscenti; colonne = archi entranti. L'aggiunta/rimozione di un nodo modifica le dimensioni della matrice e può cambiare gli indici degli altri nodi.

**TODO (12 metodi):** `addNode`, `removeNode`, `getNodeOf`, `getNodeIndexOf`, `getAdjacentNodesOf`, `getPredecessorNodesOf`, `addEdge`, `removeEdge`, `containsEdge`, `getEdges`, `getEdgesOf`, `getIngoingEdgesOf`.

Il costruttore, `clear`, `nodeCount`, `edgeCount`, `isDirected` e l'helper `requireIndex` sono forniti.

## Parte C - Visita in ampiezza: `BFSVisitor<L>`

**TODO (1 metodo):** `BFSVisit(Graph<L> g, GraphNode<L> source)`.

BFS usa una **coda FIFO**. Parte da una sorgente e visita solo i nodi raggiungibili seguendo le adiacenze; per i grafi orientati valgono solo gli archi uscenti. All'inizio si reimpostano tutti i nodi a `COLOR_WHITE`, `integerDistance = -1`, `previous = null`. Alla scoperta di un nodo si passa a `COLOR_GREY`, si fissa il suo predecessore e si assegna la distanza in **numero minimo di archi**. Alla conclusione si passa a `COLOR_BLACK` e si chiama `visitNode`.

Il callback `visitNode(GraphNode<L>)` è già implementato come metodo vuoto e può essere ridefinito in una sottoclasse. Deve essere chiamato **una sola volta per nodo raggiungibile, quando il nodo è stato completato**, non alla scoperta. I nodi irraggiungibili restano bianchi e con distanza -1. La BFS **ignora i pesi**: per i cammini minimi pesati si userà Dijkstra.

## Parte D - Visita in profondità: `DFSVisitor<L>`

**TODO (2 metodi):** `DFSVisit(Graph<L> g)` e `recDFS(Graph<L> g, GraphNode<L> u)`.

La DFS esplora ricorsivamente gli archi uscenti. Prima azzera `time` e reimposta tutti i nodi a bianco, `previous = null`, `enteringTime = exitingTime = -1`. Poi avvia una DFS ricorsiva da **ogni nodo ancora bianco**: in presenza di più componenti si ottiene una **foresta DFS**, non soltanto un albero.

Un nodo appena scoperto diventa grigio, incrementa `time` e registra `enteringTime`; dopo la visita ricorsiva degli adiacenti bianchi diventa nero, incrementa nuovamente `time`, registra `exitingTime` e chiama `visitNode`. Dopo una visita completa con `n` nodi, i tempi sono tutti distinti e compresi tra 1 e `2n`, con `enteringTime < exitingTime`. Il predecessore di ciascun nodo, esclusa la radice della componente, è il padre nell'albero DFS.

**Attenzione:** il callback `visitNode` è eseguito **alla conclusione** della DFS, non alla scoperta. È disponibile come esempio di riuso mediante override, senza modificare gli algoritmi.

## Ordine di lavoro consigliato

1. Completare la rappresentazione con `Map`: nodi, insiemi degli archi, adiacenze.
2. Completare la matrice: inserimento nodi, celle, archi entranti/uscenti, rimozioni.
3. Scrivere BFS e verificarla prima su un piccolo grafo non orientato con un nodo isolato, poi su uno orientato con archi non simmetrici.
4. Scrivere la DFS ricorsiva e verificare una foresta, i tempi di ingresso/uscita e gli archi di scoperta.
5. Eseguire anche i test con cicli, cappi, due visite consecutive e sorgenti rappresentate da oggetti equivalenti ma non identici.

L'ordine di iterazione degli insiemi (`HashSet`, `HashMap`) **non è garantito**. Due BFS possono visitare in ordine differente nodi alla stessa distanza; due DFS possono costruire foreste differenti. I test verificano le **proprietà invarianti**, non uno specifico ordine arbitrario.

## Complessità e rapporto con le strutture dati

Lo schema classico BFS/DFS visita ciascun nodo una volta e analizza ciascun arco un numero costante di volte: su liste di adiacenza e con accessi efficienti ai nodi è `O(|V|+|E|)`. Con una matrice l'enumerazione dei vicini richiede la scansione delle righe, quindi in genere `O(|V|^2)`; inoltre il contratto `Graph` consente implementazioni con costi diversi per cercare un nodo a partire dall'etichetta. La complessità effettiva dipende **anche dai costi dei metodi dell'astrazione**.

## Test, compilazione, Javadoc e consegna

Dalla cartella `graph-1` del progetto Maven (Java 8):

```bash
mvn test
mvn javadoc:javadoc
```

I test JUnit contengono commenti didattici; i test dei metodi TODO possono fallire finché questi non sono stati completati. Per le visite, il metodo `visitNode` può essere ridefinito nelle classi di test per verificare il momento del callback. Una visita riutilizza i metadati dei nodi: eseguirne un'altra li reimposta secondo il nuovo algoritmo.

**Consegna su Moodle:** inviare soltanto le quattro classi Java implementate, con le dichiarazioni di package e i nomi originali:

- `MapAdjacentListUndirectedGraph.java`
- `AdjacencyMatrixDirectedGraph.java`
- `BFSVisitor.java`
- `DFSVisitor.java`

Le classi `Graph`, `GraphNode`, `GraphEdge` e i test sono già forniti e non devono essere consegnati. Non consegnare `target` né le dipendenze Maven.
