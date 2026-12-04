# Alberi binari di ricerca (BST) — Laboratorio ASDL

## Obiettivi dell'esercitazione

Implementare in Java un **albero binario di ricerca (Binary Search Tree)** attraverso nodi collegati, sviluppando la capacità di ragionare sulla ricorsione e di mantenere coerenti i riferimenti tra nodi durante modifiche strutturali.

Gli obiettivi specifici sono:

- riconoscere e mantenere la **proprietà di ordinamento** del BST;
- programmare ricerca, inserimento e visita *in-order* in modo ricorsivo;
- gestire i riferimenti `left`, `right` e `parent` senza creare collegamenti incoerenti;
- individuare predecessore e successore usando i riferimenti ai padri;
- gestire i tre casi della cancellazione: foglia, nodo con un figlio, nodo con due figli;
- discutere la complessità delle operazioni in funzione dell'**altezza** `h`.

**Riferimenti teorici:** slide `L7-BST.pdf` per le operazioni sugli alberi binari di ricerca; slide `L5-strutture.pdf` per alberi, rappresentazioni collegate e visite.

## Progetto e consegna

- Cartella Maven: `bst`.
- Classe da completare e consegnare: **`BinarySearchTree.java`**.
- Package della versione studenti: `it.unicam.cs.asdl.esbst`.
- Classe di test: `BinarySearchTreeTest` e `BinarySearchTreeInvariantiTest`.
- Java SE 8, test JUnit 5. Non modificare firme pubbliche, package o test.

La classe `BinarySearchTree<E extends Comparable<E>>` implementa un **insieme di chiavi distinte**: due oggetti il cui `compareTo()` restituisce zero sono considerati la stessa chiave, quindi il secondo inserimento restituisce `false`. Le chiavi `null` non sono ammesse.

La struttura contiene una radice `root` e un contatore `size`. La classe interna non statica `RecBST` conserva una chiave `label` e tre riferimenti: `left`, `right`, `parent`. Il padre della radice è `null`, come pure ogni figlio assente.

### Invarianti fondamentali

Per un nodo `v`, tutte le chiavi del sottoalbero sinistro sono **strettamente minori** di `v.label` e tutte le chiavi del destro sono **strettamente maggiori**; i riferimenti `parent` devono essere reciproci rispetto a `left`/`right`. La radice ha sempre padre `null`. Il contatore `size` coincide con il numero di nodi raggiungibili dalla radice.

L'altezza è misurata in **archi**: `height(null) = -1`, `height(foglia) = 0`. In un BST non bilanciato l'altezza può diventare `n-1`; le operazioni lungo un singolo cammino richiedono `O(h)`, mentre la visita completa richiede `O(n)`.

## Metodi da implementare

I sette TODO si trovano nella classe interna `RecBST`. I metodi pubblici della classe esterna sono già predisposti per utilizzarli.

| TODO | Metodo | Indicazioni |
|---|---|---|
| BST 1 | `computeHeight()` | Ricorsione sui figli, con convenzione della foglia pari a 0. |
| BST 2 | `search(E key)` | Con `compareTo`, scegliere un solo figlio a ogni passo. |
| BST 3 | `insert(E key)` | Evitare duplicati; quando si crea una foglia assegnarle il padre. |
| BST 4 | `addLabelsInOrder(List<E> result)` | Visita sinistra–nodo–destra, riutilizzando la lista ricevuta. |
| BST 5 | `getSuccessorNode()` | Minimo del sottoalbero destro oppure risalita tramite `parent`. |
| BST 6 | `getPredecessorNode()` | Massimo del sottoalbero sinistro oppure risalita tramite `parent`. |
| BST 7 | `deleteSelfLabel()` | Distinguere 0, 1, 2 figli, preservando tutti i collegamenti. |

**Metodi già svolti:** `getMinNode()`, `getMaxNode()`, `inOrderVisit()` e `replaceNode(...)`. Esaminare la loro implementazione e le Javadoc: sono esempi e strumenti per gli altri metodi.

### Predecessore e successore: due possibilità

Per il successore di un nodo `x`:

1. se `x.right != null`, prendere il **minimo del sottoalbero destro**;
2. altrimenti risalire attraverso `parent` finché si incontra il primo antenato di cui il percorso proviene da sinistra.

Il predecessore si ottiene simmetricamente. Non è necessario creare un insieme di antenati: l'algoritmo usa `O(1)` memoria ausiliaria e `O(h)` tempo. Le funzioni restituiscono `null` se non c'è una chiave immediatamente maggiore/minore. Le API pubbliche segnalano con `IllegalArgumentException` le chiavi di partenza non presenti nell'albero.

### Cancellazione: significato dei tre casi

- **Foglia:** si scollega direttamente il nodo.
- **Un solo figlio:** il figlio subentra nel collegamento con il padre (o diventa la radice).
- **Due figli:** si cerca il successore, cioè il minimo del sottoalbero destro; si copia la sua etichetta nel nodo da eliminare e poi si scollega **fisicamente il successore**, che non possiede un figlio sinistro.

Il metodo già implementato `replaceNode(old, child)` gestisce i puntatori quando `old` ha al massimo un figlio. Il metodo pubblico `remove()` decrementa `size`: **non decrementarlo anche dentro `deleteSelfLabel()`**.

Questa è la strategia di *copia della chiave* descritta nelle slide. Esiste anche il trapianto fisico dell'intero nodo successore, ma **non è richiesto**.

## Percorso di lavoro consigliato

1. Importare in IntelliJ la **cartella `bst` che contiene `pom.xml`** come progetto Maven.
2. Leggere la Javadoc della classe, di `RecBST` e dei metodi contrassegnati `TODO`.
3. Implementare `computeHeight`, `search`, `insert`, `addLabelsInOrder`, controllando subito i test pertinenti.
4. Implementare predecessore e successore. Provare sia il caso del sottoalbero presente sia quello che richiede di risalire agli antenati.
5. Implementare `deleteSelfLabel`. Provare separatamente foglie, nodi con un figlio, nodi con due figli e cancellazione della radice.
6. Eseguire tutti i test; leggere i commenti dei test e distinguere gli errori di ordinamento da quelli nei collegamenti `parent`.
7. Verificare che non restino `TODO` o `UnsupportedOperationException` nella soluzione da consegnare.

## Test, compilazione e documentazione

```sh
mvn test
mvn -DskipTests compile
mvn javadoc:javadoc
```

La documentazione HTML è generata normalmente in `target/reports/apidocs/index.html`.

- `BinarySearchTreeTest`: comportamento dell'API, casi base, ricerca, visite e cancellazioni.
- `BinarySearchTreeInvariantiTest`: collegamenti padre–figli, casi non banali e confronto con `TreeSet` su sequenze di operazioni.

**I test fanno parte del materiale didattico**: non vanno modificati per farli passare. Nella versione studenti alcuni test falliranno finché i metodi assegnati non saranno implementati.

## Consegna su Moodle

Caricare **solo `BinarySearchTree.java`**, completo, con la dichiarazione di package `it.unicam.cs.asdl.esbst`. Non caricare l'intero progetto, i test, i file compilati o la cartella `target`. Fare riferimento all'attività Moodle per la scadenza.
