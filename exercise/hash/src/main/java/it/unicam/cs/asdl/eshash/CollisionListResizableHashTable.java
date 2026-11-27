package it.unicam.cs.asdl.eshash;

import java.util.*;

/**
 * Insieme ({@link java.util.Set}) implementato mediante hashing con
 * <em>liste di collisione</em> (separate chaining).
 * <p>Ogni cella dell'array identifica un bucket contenente la testa di una
 * lista di nodi. {@code hashCode()} determina il bucket tramite la funzione
 * {@link PrimaryHashFunction}; {@code equals()} distingue gli elementi in
 * quel bucket. Gli elementi {@code null} non sono ammessi.</p>
 * <p>La capacità parte da 16 e raddoppia quando il numero di elementi supera
 * il 75% della capacità. Il ridimensionamento richiede di ricalcolare
 * l'indice di <strong>tutti</strong> gli elementi. L'iteratore è fail-fast:
 * se cambia strutturalmente l'insieme, segnala l'alterazione.</p>
 * <p><strong>Obiettivo didattico:</strong> contratti Java Set, collisioni,
 * chaining, resize, complessità media attesa e iterazione su array di liste.</p>
 * @param <E> tipo degli elementi conservati nell’insieme
 */
public class CollisionListResizableHashTable<E> implements Set<E> {

    /*
     * La capacità iniziale. E' una potenza di due e quindi la capacità sarà
     * sempre una potenza di due, in quanto ogni resize raddoppia la tabella.
     */
    private static final int INITIAL_CAPACITY = 16;

    /*
     * Fattore di bilanciamento di default. Tipico valore.
     */
    private static final double LOAD_FACTOR = 0.75;

    /*
     * Numero di elementi effettivamente presenti nella hash table in questo
     * momento. ATTENZIONE: questo valore è diverso dalla capacity, che è la
     * lunghezza attuale dell'array di Object che rappresenta la tabella.
     */
    private int size;

    /*
     * L'idea è che l'elemento in posizione i della tabella hash è un bucket che
     * contiene null oppure il puntatore al primo nodo di una lista concatenata
     * di elementi. La classe interna Node<E> rappresenta ciascun nodo
     * della catena e contiene un riferimento al nodo successivo.
     * 
     * ATTENZIONE: la tabella hash vera e propria può essere solo un generico
     * array di Object e non di Node<E> per una impossibilità del compilatore di
     * accettare di creare array a runtime con un tipo generics. Ciò infatti
     * comporterebbe dei problemi nel sistema di check dei tipi Java che, a
     * run-time, potrebbe eseguire degli assegnamenti in violazione del tipo
     * effettivo della variabile. Quindi usiamo un array di Object che
     * riempiremo sempre con null o con puntatori a oggetti di tipo Node<E>.
     * 
     * Per inserire un elemento nella tabella possiamo usare il polimorfismo di
     * Object:
     * 
     * this.table[i] = new Node<E>(item, next);
     * 
     * ma quando dobbiamo prendere un elemento dalla tabella saremo costretti a
     * fare un cast esplicito:
     * 
     * Node<E> myNode = (Node<E>) this.table[i];
     * 
     * Ci sarà dato un warning di cast non controllato, ma possiamo eliminarlo
     * con l’annotazione @SuppressWarnings("unchecked") sul punto in cui
     * il cast è necessario e sappiamo che il bucket contiene un Node<E>.
     */
    private Object[] table;

    /*
     * Funzion di hash primaria usata da questa hash table. Va inizializzata nel
     * costruttore all'atto di creazione dell'oggetto.
     */
    private final PrimaryHashFunction phf;

    /*
     * Contatore del numero di modifiche. Serve per rendere l'iterator
     * fail-fast.
     */
    private int modCount;

    // I due metodi seguenti sono di comodo per gestire la capacity e la soglia
    // oltre la quale bisogna fare il resize.

    /* Numero di elementi della tabella corrente */
    private int getCurrentCapacity() {
        return this.table.length;
    }

    /*
     * Valore corrente soglia oltre la quale si deve fare la resize,
     * getCurrentCapacity * LOAD_FACTOR
     */
    private int getCurrentThreshold() {
        return (int) (getCurrentCapacity() * LOAD_FACTOR);
    }

    /**
     * Costruisce un insieme vuoto con capacità iniziale 16.
     * @param phf strategia per il calcolo del bucket (non null)
     * @throws NullPointerException se phf è null
     */
    public CollisionListResizableHashTable(PrimaryHashFunction phf) {
        this.phf = java.util.Objects.requireNonNull(phf, "Funzione hash primaria obbligatoria");
        this.table = new Object[INITIAL_CAPACITY];
        this.size = 0;
        this.modCount = 0;
    }

    /** Numero di elementi distinti presenti, non numero di bucket. */
    @Override
    public int size() {
        return this.size;
    }

    /** Indica se l’insieme è vuoto: la capacità può essere comunque positiva. */
    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }

    /** Ricerca la chiave nel solo bucket determinato dall’hash. All’interno della lista di collisione il confronto deve usare equals(). */
    @Override
    public boolean contains(Object o) {
        if(o == null) throw new NullPointerException("Elemento null");
        int bucket = this.phf.hash(o.hashCode(), this.getCurrentCapacity());
        Node<E> start = this.getFirstNodeOfBucket(bucket);
        while(start != null){
            if(start.item.equals(o)) return true;
            start = start.next;
        }
        return false;
    }

    /** Crea un iteratore sull’insieme, senza ordine prestabilito. Deve visitare ogni elemento una volta e rilevare modifiche strutturali. */
    @Override
    public Iterator<E> iterator() {
        return new Itr();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException("Operazione non supportata");
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException("Operazione non supportata");
    }

    /** Inserisce una nuova chiave se non è già presente. Al superamento della soglia esegue il rehashing, senza duplicare elementi. */
    @Override
    public boolean add(E e) {
        if(e == null) throw new NullPointerException("Elemento null");
        int bucket = this.phf.hash(e.hashCode(), this.getCurrentCapacity());
        Node<E> start = this.getFirstNodeOfBucket(bucket);
        boolean success = this.addToBucket(start, e);
        if(success){
            this.size++;
            this.modCount++;
            if(this.size > this.getCurrentThreshold()) this.resize();
        }
        return success;
    }

    /**
     * Aggiunge in elemento in testa alla lista contenuta da table[phf.hash(e.hashCode(), table.length)]
     * @param start primo elemento della lista
     * @param e elemento da aggiungere
     * @return true se l'elemento è stato accodato con successo, false altrimenti
     */
    private boolean addToBucket(Node<E> start, E e){
        Node<E> node = new Node<>(e, null);
        if(start == null){ //inizio nuova lista
            this.table[this.phf.hash(e.hashCode(), this.table.length)] = node;
        }else{
            Node<E> prev = null; //alla fine del while conterrà l'ultimo elemento della lista
            while(start != null){
                if(start.item.equals(e)) return false;
                prev = start;
                start = start.next;
            }
            prev.next = node;
        }
        return true;
    }

    /*
     * Raddoppia la tabella corrente e riposiziona tutti gli elementi. Da
     * chiamare quando this.size diventa maggiore di getCurrentThreshold()
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        Object[] newTable = new Object[this.table.length * 2];
        for(Object o : this.table){
            Node<E> start = (Node<E>) o;
            while(start != null){
                int bucket = this.phf.hash(start.item.hashCode(), newTable.length);
                newTable[bucket] = new Node<>(start.item, (Node<E>) newTable[bucket]);
                start = start.next;
            }
        }
        this.table = newTable;
    }

    /** Elimina l’elemento equivalente secondo equals() e collega il predecessore al successore; non ridimensiona verso il basso. */
    @Override
    public boolean remove(Object o) {
        if(o == null) throw new NullPointerException("Elemento null");
        int bucket = this.phf.hash(o.hashCode(), this.getCurrentCapacity());
        Node<E> start = this.getFirstNodeOfBucket(bucket);
        Node<E> prev = null;
        boolean removed = false;
        while(start != null && !removed){
            if(start.item.equals(o)){
                this.removeFromBucket(start, prev);
                this.size--;
                this.modCount++;
                removed = true;
            }
            prev = start;
            start = start.next;
        }
        return removed;
    }

    /**
     * Rimuove un elemento dal bucket a cui è associato. Se prev è null, remove viene considerato il primo elemento del
     * bucket.
     * @param remove Nodo della lista da rimuovere
     * @param prev Nodo precedente di remove
     */
    private void removeFromBucket(Node<E> remove, Node<E> prev) {
        if(prev == null){
            this.table[this.phf.hash(remove.item.hashCode(), this.getCurrentCapacity())] = remove.next;
        }else{
            prev.next = remove.next;
        }
    }

    /** Verifica che tutti gli elementi di c siano presenti; la collezione vuota dà true. */
    @Override
    public boolean containsAll(Collection<?> c) {
        // utilizzare un iteratore della collection e chiamare il metodo
        // contains
        if (c == null)
            throw new NullPointerException("ContainsAll di collection null");
        Iterator<?> iter = c.iterator();
        while (iter.hasNext()) {
            Object item = iter.next();
            if (item == null)
                throw new NullPointerException(
                        "ContainsAll di collection che contiene elementi null");
            if (!this.contains(item))
                return false;
        }
        // Tutti gli elementi sono risultati presenti e non nulli
        return true;
    }

    /** Inserisce tutti gli elementi della collezione; restituisce true se almeno uno era nuovo. */
    @Override
    public boolean addAll(Collection<? extends E> c) {
        // utilizzare un iteratore della collection e chiamare il metodo add
        if (c == null)
            throw new NullPointerException("AddAll di collection null");
        boolean changed = false;
        Iterator<? extends E> iter = c.iterator();
        while (iter.hasNext()) {
            // utilizzo il polimorfismo da sottoclasse sul tipo E
            E item = iter.next();
            if (item == null)
                throw new NullPointerException(
                        "AddAll di collection che contiene elementi null");
            // Usare OR non cortocircuitato: ogni elemento va elaborato,
            // anche dopo aver già modificato l'insieme.
            changed = changed | this.add(item);
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException("Operazione non supportata");
    }

    /** Rimuove tutti gli elementi della collezione c; restituisce true se cambia l’insieme. */
    @Override
    public boolean removeAll(Collection<?> c) {
        // utilizzare un iteratore della collection e chiamare il metodo remove
        if (c == null)
            throw new NullPointerException("RemoveAll di collection null");
        boolean changed = false;
        Iterator<?> iter = c.iterator();
        while (iter.hasNext()) {
            // utilizzo il polimorfismo di Object
            Object item = iter.next();
            if (item == null)
                throw new NullPointerException(
                        "RemoveAll di collection che contiene elementi null");
            // Usare OR non cortocircuitato: ogni elemento va elaborato,
            // anche dopo aver già effettuato una rimozione.
            changed = changed | this.remove(item);
        }
        return changed;
    }

    /** Svuota l’insieme e ripristina la capacità iniziale. Questa è una modifica strutturale, perciò non deve riabilitare iteratori creati in precedenza. */
    @Override
    public void clear() {
        // Ritorno alla situazione iniziale
        this.table = new Object[INITIAL_CAPACITY];
        this.size = 0;
        this.modCount++;
    }

    private Node<E> getFirstNodeOfBucket(int bucket) {
        return getFirstNodeOfBucket(this.table, bucket);
    }
    @SuppressWarnings("unchecked")
    private Node<E> getFirstNodeOfBucket(Object[] table, int bucket){
        return (Node<E>) table[bucket];
    }

    /**
     * Nodo di una catena. La visibilità protected permette l’ispezione
     * dei nodi nei test, senza renderli parte dell’API pubblica.
     * @param <E> tipo dell’elemento memorizzato
     */
    protected static class Node<E> {
        /** Elemento conservato nel nodo. */
        protected E item;

        /** Riferimento al nodo seguente; null sull’ultimo nodo. */
        protected Node<E> next;

        /*
         * Crea un nodo "singolo" equivalente a una lista con un solo elemento.
         */
        Node(E item, Node<E> next) {
            this.item = item;
            this.next = next;
        }
    }

    /*
     * L’iteratore visita i bucket dell’array e, all’interno di ciascuno,
     * scorre la catena di collisioni. L’ordine non è garantito.
     * Classe che realizza un iteratore per questa hash table. L'ordine in cui
     * vengono restituiti gli oggetti presenti non è rilevante, ma ogni oggetto
     * presente deve essere restituito dall'iteratore una e una sola volta.
     * L'iteratore deve essere fail-fast, cioè deve lanciare una eccezione
     * ConcurrentModificationException se a una chiamata di next() si "accorge"
     * che la tabella è stata cambiata rispetto a quando l'iteratore è stato
     * creato.
     */
    private class Itr implements Iterator<E> {
        private int currentBucket;
        private Node<E> currentNode;
        private final int numeroModificheAtteso;

        private Itr() {
            this.numeroModificheAtteso = modCount;
        }

        @Override
        public boolean hasNext() {
            this.checkModCount();
            while(currentBucket < table.length && currentNode == null){
                currentNode = getFirstNodeOfBucket(currentBucket);
                currentBucket++;
            }
            return currentNode != null;
        }

        @Override
        public E next() {
            if(!this.hasNext()) throw new NoSuchElementException("Iteratore terminato");
            E item = currentNode.item;
            currentNode = currentNode.next;
            return item;
        }

        private void checkModCount(){
            if(this.numeroModificheAtteso != modCount){
                throw new ConcurrentModificationException("Collezione modificato");
            }
        }

    }

    /** Accesso protetto per i test didattici.
     * @return array dei bucket, contenente null o riferimenti a Node
     */
    protected Object[] getTable() {
        return this.table;
    }

    /** Accesso protetto per i test didattici.
     * @return funzione hash primaria scelta nel costruttore
     */
    protected PrimaryHashFunction getPhf() {
        return this.phf;
    }

}
