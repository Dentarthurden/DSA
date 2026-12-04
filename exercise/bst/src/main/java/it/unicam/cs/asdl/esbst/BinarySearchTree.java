package it.unicam.cs.asdl.esbst;

import java.util.ArrayList;
import java.util.List;

/**
 * Albero binario di ricerca (BST) non bilanciato, con chiavi distinte.
 *
 * <p><b>Invariante di ordinamento.</b> Per ogni nodo con etichetta {@code k},
 * tutte le chiavi del sottoalbero sinistro sono strettamente minori di
 * {@code k}, mentre quelle del sottoalbero destro sono strettamente maggiori.
 * La relazione di uguaglianza fra chiavi è stabilita da {@code compareTo == 0}:
 * non si richiede che {@code equals()} coincida con tale relazione.
 * Non si accettano valori {@code null}.
 *
 * <p><b>Rappresentazione collegata.</b> Ogni {@link RecBST} memorizza i riferimenti
 * {@code left}, {@code right} e {@code parent}. Il nodo radice ha padre
 * {@code null}; il BST vuoto ha radice {@code null}. Le operazioni strutturali
 * devono mantenere coerenti entrambi i versi dei collegamenti.
 *
 * <p><b>Complessita'.</b> Ricerca, inserimento, minimo/massimo, predecessore,
 * successore e cancellazione richiedono tempo {@code O(h)} per un albero di
 * altezza {@code h} (con la convenzione altezza(vuoto) = -1).
 * Poichè questo BST non si bilancia, in un caso degenere {@code h = n-1}.
 * Le visite e il calcolo dell'altezza richiedono {@code O(n)} tempo.
 *
 * @param <E> tipo delle chiavi, dotato di ordinamento naturale
 */
public class BinarySearchTree<E extends Comparable<E>> {

    /**
     * Radice; {@code null} identifica l'albero vuoto.
     */
    private RecBST root;
    /**
     * Numero di nodi, equivalente al numero di chiavi distinte.
     */
    private int size;

    /**
     * Costruisce un BST vuoto.
     */
    public BinarySearchTree() {
    }

    /**
     * Costruisce un BST formato da un solo nodo.
     *
     * @param label chiave del nodo iniziale
     * @throws NullPointerException se {@code label} è null
     */
    public BinarySearchTree(E label) {
        if (label == null) throw new NullPointerException("Chiave null");
        root = new RecBST(label);
        size = 1;
    }

    /**
     * Verifica se la struttura è vuota.
     *
     * @return {@code true} quando il BST non ha nodi
     */
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Restituisce il numero di chiavi memorizzate.
     *
     * @return numero di nodi (i duplicati non vengono inseriti)
     */
    public int size() {
        return size;
    }

    /**
     * Svuota l'albero; non conserva collegamenti ai precedenti nodi.
     */
    public void clear() {
        root = null;
        size = 0;
    }

    /**
     * Calcola l'altezza mediante ricorsione, senza memorizzarla nei nodi.
     *
     * @return -1 se vuoto, 0 se composto da una foglia, altrimenti il massimo
     * numero di archi dalla radice a una foglia
     */
    public int getHeight() {
        return root == null ? -1 : root.computeHeight();
    }

    /**
     * Accoda a una lista esistente le chiavi del BST in ordine crescente.
     * I precedenti elementi della lista non sono modificati.
     *
     * @param target lista di destinazione
     * @throws NullPointerException se {@code target} è null
     */
    public void addOrderedLabelsTo(List<E> target) {
        if (target == null) throw new NullPointerException("Lista null");
        if (root != null) root.addLabelsInOrder(target);
    }

    /**
     * Crea una lista con tutte le chiavi in ordine crescente.
     *
     * @return nuova lista contenente tutte le chiavi in ordine crescente
     */
    public List<E> getOrderedLabels() {
        List<E> result = new ArrayList<>();
        addOrderedLabelsTo(result);
        return result;
    }

    /**
     * Cerca una chiave rispettando la proprietà di ordinamento del BST.
     *
     * @param label chiave da cercare
     * @return {@code true} se esiste una chiave equivalente secondo compareTo
     * @throws NullPointerException se {@code label} è null
     */
    public boolean contains(E label) {
        if (label == null) throw new NullPointerException("Chiave null");
        return root != null && root.search(label) != null;
    }

    /**
     * Individua la chiave minima del BST.
     *
     * @return minimo, oppure null se il BST è vuoto
     */
    public E getMin() {
        return root == null ? null : root.getMinNode().label;
    }

    /**
     * Individua la chiave massima del BST.
     *
     * @return massimo, oppure null se il BST è vuoto
     */
    public E getMax() {
        return root == null ? null : root.getMaxNode().label;
    }

    /**
     * Trova la chiave strettamente successiva a una chiave presente nel BST.
     * La chiave indicata deve esistere; se è la massima si restituisce null.
     *
     * @param label chiave di partenza
     * @return chiave successiva, o null se non esiste
     * @throws NullPointerException     se label è null
     * @throws IllegalArgumentException se label non è presente
     */
    public E getSuccessor(E label) {
        RecBST n = requireNode(label);
        RecBST s = n.getSuccessorNode();
        return s == null ? null : s.label;
    }

    /**
     * Trova la chiave strettamente precedente a una chiave presente nel BST.
     * La chiave indicata deve esistere; se è la minima si restituisce null.
     *
     * @param label chiave di partenza
     * @return chiave precedente, o null se non esiste
     * @throws NullPointerException     se label è null
     * @throws IllegalArgumentException se label non è presente
     */
    public E getPredecessor(E label) {
        RecBST n = requireNode(label);
        RecBST p = n.getPredecessorNode();
        return p == null ? null : p.label;
    }

    /**
     * Inserisce una nuova chiave se non è già presente.
     *
     * @param label chiave da inserire
     * @return true se è stato creato un nuovo nodo; false per un duplicato
     * @throws NullPointerException se label è null
     */
    public boolean add(E label) {
        if (label == null) throw new NullPointerException("Chiave null");
        if (root == null) {
            root = new RecBST(label);
            size = 1;
            return true;
        }
        if (root.insert(label)) {
            size++;
            return true;
        }
        return false;
    }

    /**
     * Cancella una chiave presente, se esiste.
     *
     * @param label chiave da eliminare
     * @return true se un nodo è stato rimosso; false se la chiave non esiste
     * @throws NullPointerException se label è null
     */
    public boolean remove(E label) {
        if (label == null) throw new NullPointerException("Chiave null");
        RecBST node = root == null ? null : root.search(label);
        if (node == null) return false;
        node.deleteSelfLabel();
        size--;
        return true;
    }

    /**
     * Accesso alla radice destinato all'ispezione strutturale durante i test.
     * Non usare questo metodo per modificare l'albero dall'esterno.
     *
     * @return radice, o null per albero vuoto
     */
    protected RecBST getRoot() {
        return root;
    }

    /**
     * Individua un nodo esistente, o segnala l'assenza della chiave.
     *
     * @param label etichetta non nulla
     * @return riferimento al nodo cercato
     */
    private RecBST requireNode(E label) {
        if (label == null) throw new NullPointerException("Chiave null");
        RecBST node = root == null ? null : root.search(label);
        if (node == null)
            throw new IllegalArgumentException("Chiave assente: " + label);
        return node;
    }

    /**
     * Trapianto di un nodo che ha al massimo un figlio: sostituisce fisicamente
     * {@code old} con {@code child} nel collegamento con il suo genitore.
     *
     * <p>Viene lasciato già implementato per isolare il delicato aggiornamento
     * dei riferimenti. Attenzione al caso in cui old è la radice.
     */
    private void replaceNode(RecBST old, RecBST child) {
        RecBST parent = old.parent;
        if (parent == null) root = child;
        else if (parent.left == old) parent.left = child;
        else if (parent.right == old) parent.right = child;
        else
            throw new IllegalStateException("Collegamento parent incoerente");
        if (child != null) child.parent = parent;
        old.parent = null;
        old.left = null;
        old.right = null;
    }

    /**
     * Nodo di un BST; una istanza rappresenta un sottoalbero non vuoto.
     *
     * <p>È una classe interna non statica: può usare il riferimento implicito
     * al {@code BinarySearchTree} che la contiene (vedi replaceNode).
     */
    protected class RecBST {
        private E label;
        private RecBST left;
        private RecBST right;
        private RecBST parent;

        /**
         * Crea un nodo foglia senza padre; il collegamento verrà assegnato
         * dall'inserimento nella posizione appropriata.
         *
         * @param label chiave del nuovo nodo
         */
        protected RecBST(E label) {
            this.label = label;
        }

        /**
         * Costruttore esplicito, utile a comprendere la rappresentazione collegata.
         * I link passati devono essere coerenti con l'invariante dei padri.
         *
         * @param label   chiave
         * @param aLeft   sottoalbero sinistro (eventualmente null)
         * @param aRight  sottoalbero destro (eventualmente null)
         * @param aParent padre (null soltanto per la radice)
         */
        protected RecBST(E label, RecBST aLeft, RecBST aRight, RecBST aParent) {
            this.label = label;
            this.left = aLeft;
            this.right = aRight;
            this.parent = aParent;
        }

        /**
         * Legge l'etichetta del nodo.
         *
         * @return chiave del nodo
         */
        protected E getLabel() {
            return label;
        }

        /**
         * Aggiorna l'etichetta del nodo.
         *
         * @param label nuova etichetta, che deve rispettare l'ordinamento del BST
         */
        protected void setLabel(E label) {
            this.label = label;
        }

        /**
         * Accede al sottoalbero sinistro.
         *
         * @return figlio sinistro (null se assente)
         */
        protected RecBST getLeft() {
            return left;
        }

        /**
         * Aggiorna il riferimento al figlio sinistro.
         *
         * @param left nuovo figlio sinistro
         */
        protected void setLeft(RecBST left) {
            this.left = left;
        }

        /**
         * Accede al sottoalbero destro.
         *
         * @return figlio destro (null se assente)
         */
        protected RecBST getRight() {
            return right;
        }

        /**
         * Aggiorna il riferimento al figlio destro.
         *
         * @param right nuovo figlio destro
         */
        protected void setRight(RecBST right) {
            this.right = right;
        }

        /**
         * Accede al riferimento verso il padre.
         *
         * @return padre (null per la radice)
         */
        protected RecBST getParent() {
            return parent;
        }

        /**
         * Aggiorna il riferimento al nodo padre.
         *
         * @param parent nuovo padre
         */
        protected void setParent(RecBST parent) {
            this.parent = parent;
        }

        /**
         * TODO BST 1 - Calcolo ricorsivo dell'altezza.
         *
         * <p>Altezza(null) = -1; altezza(foglia) = 0. Calcolare ricorsivamente
         * l'altezza dei figli esistenti, e restituire 1 + il massimo.
         *
         * @return altezza del sottoalbero con questa radice
         */
        protected int computeHeight() {
            int leftHeight = this.left == null ? -1 : this.left.computeHeight();
            int rightHeight = this.right == null ? -1 : this.right.computeHeight();
            return 1 + Math.max(leftHeight, rightHeight);
        }

        /**
         * TODO BST 2 - Ricerca ricorsiva.
         *
         * <p>Confrontare la chiave con label mediante compareTo. In caso di
         * uguaglianza ritornare this, altrimenti cercare nel figlio corretto;
         * se tale figlio non esiste ritornare null.
         *
         * @param key chiave da cercare, non nulla
         * @return il nodo con chiave equivalente, oppure null
         */
        protected RecBST search(E key) {
            if(key.compareTo(this.label) == 0) return this;
            if(this.left != null && key.compareTo(this.label) < 0) return this.left.search(key);
            if(this.right != null && key.compareTo(this.label) > 0) return this.right.search(key);
            return null;
        }

        /**
         * TODO BST 3 - Inserimento ricorsivo senza duplicati.
         *
         * <p>Se una chiave è già presente (compareTo == 0), ritornare false.
         * Altrimenti scendere nel figlio appropriato. Se il figlio manca,
         * creare una foglia, collegarla e impostare il riferimento parent.
         *
         * @param key chiave non nulla
         * @return true quando viene effettivamente creato un nodo
         */
        protected boolean insert(E key) {
            if(key.compareTo(this.label) == 0) return false;
            if(key.compareTo(this.label) < 0){
                if(this.left != null) return this.left.insert(key);
                this.left = new RecBST(key, null, null, this);
            }else{ //key > label unico caso rimanente
                if(this.right != null) return this.right.insert(key);
                this.right = new RecBST(key, null, null, this);
            }
            return true; //se arriviamo qui uno tra left e right era null
        }

        /**
         * TODO BST 4 - Visita simmetrica ricorsiva (sinistra, nodo, destra).
         *
         * <p>Aggiungere le chiavi alla lista fornita SENZA creare nuove liste
         * nelle chiamate ricorsive: in questo modo si evita di copiare ogni
         * volta i risultati parziali.
         *
         * @param result lista non nulla, modificata in-place
         */
        protected void addLabelsInOrder(List<E> result) {
            if(this.left != null){
                this.left.addLabelsInOrder(result);
            }
            result.add(this.label);
            if(this.right != null){
                this.right.addLabelsInOrder(result);
            }
        }

        /**
         * Esempio fornito: usa addLabelsInOrder per ottenere una nuova lista.
         *
         * @return chiavi del sottoalbero in ordine crescente
         */
        protected List<E> inOrderVisit() {
            List<E> result = new ArrayList<>();
            addLabelsInOrder(result);
            return result;
        }

        /**
         * Esempio fornito: il minimo è il nodo raggiunto seguendo left.
         *
         * @return nodo con chiave minima nel sottoalbero
         */
        protected RecBST getMinNode() {
            return left == null ? this : left.getMinNode();
        }

        /**
         * Esempio fornito: il massimo è il nodo raggiunto seguendo right.
         *
         * @return nodo con chiave massima nel sottoalbero
         */
        protected RecBST getMaxNode() {
            return right == null ? this : right.getMaxNode();
        }

        /**
         * TODO BST 5 - Successore in ordine simmetrico.
         *
         * <p>Se il nodo ha figlio destro, ritornare il minimo di quel
         * sottoalbero. Altrimenti risalire attraverso parent finché il nodo
         * corrente è un figlio DESTRO; il primo padre dal quale si arriva
         * passando da un figlio SINISTRO è il successore.
         *
         * <p>Non costruire un insieme di antenati: sono sufficienti due
         * riferimenti a nodi e memoria ausiliaria O(1).
         *
         * @return nodo successore, o null per la chiave massima
         */
        protected RecBST getSuccessorNode() {
            if(this.right != null) return this.right.getMinNode();
            RecBST curr = this;
            RecBST parent = curr.parent;
            while(curr != null && parent != null && curr.equals(parent.right)){
                curr = curr.parent;
                parent = parent.parent;
            }
            return curr.parent;
        }

        /**
         * TODO BST 6 - Predecessore in ordine simmetrico.
         *
         * <p>Se il nodo ha figlio sinistro, ritornare il massimo di quel
         * sottoalbero. Altrimenti risalire attraverso parent finché il nodo
         * corrente è un figlio SINISTRO, cercando il primo antenato da cui
         * si sale partendo dal figlio DESTRO.
         *
         * @return nodo predecessore, o null per la chiave minima
         */
        protected RecBST getPredecessorNode() {
            if(this.left != null) return this.left.getMaxNode();
            RecBST curr = this;
            RecBST parent = curr.parent;
            while(curr != null && parent != null && curr.equals(parent.left)){
                curr = curr.parent;
                parent = parent.parent;
            }
            return curr.parent;
        }

        /**
         * TODO BST 7 - Cancellazione della chiave di questo nodo.
         *
         * <p>Distinguere i casi:
         * <ol>
         *   <li>Zero o un figlio: rimuovere fisicamente this chiamando
         *       replaceNode(this, figlio eventualmente null).</li>
         *   <li>Due figli: individuare il successore (minimo del sottoalbero
         *       destro), copiare la sua etichetta in this, poi scollegare
         *       fisicamente il successore, che ha al massimo un figlio destro.</li>
         * </ol>
         *
         * <p>Attenzione: soltanto la classe contenitore modifica size.
         * <b>Nota:</b> La scelta di copiare l'etichetta, anziché spostare il
         * nodo successore, è voluta per semplificare i collegamenti.
         */
        protected void deleteSelfLabel() {
            if(this.left == null || this.right == null){
                RecBST newParent = this.left == null ? this.right : this.left;
                replaceNode(this, newParent);
                return;
            }
            RecBST succ = this.getSuccessorNode();
            if(succ.right != null){
                succ.right.parent = succ.parent;
            }
            if(succ.parent == null){
                root = succ.right;
            }else if(succ.parent.left.equals(succ)){
                succ.parent.left = succ.right;
            }else{
                succ.parent.right = succ.right;
            }
            this.label = succ.label;
            succ.left = null;
            succ.right = null;
            succ.parent = null;
        }
    }
}
