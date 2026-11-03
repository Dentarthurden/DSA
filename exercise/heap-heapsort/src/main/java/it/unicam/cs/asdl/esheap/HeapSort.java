/**
 * 
 */
package it.unicam.cs.asdl.esheap;

import java.util.List;
/**
 * HeapSort in-place su una List con accesso indicizzato e set.
 * La parte iniziale e' un max-heap di dimensione heapSize; la parte finale
 * contiene gli elementi gia' collocati nella posizione definitiva.
 * La costruzione iniziale del max-heap è bottom-up e richiede O(n):
 * heapify può costare O(log n) alla radice, ma i molti nodi vicini alle
 * foglie hanno altezza piccola. La successiva fase di ordinamento richiede
 * O(n log n). Il conteggio dei confronti riguarda le chiamate a compareTo.
 * 
 * @author Template: Luca Tesei, Implementation: collettiva
 *
 * @param <E> tipo degli elementi, confrontabili secondo l’ordinamento naturale
 */
public class HeapSort<E extends Comparable<E>> implements SortingAlgorithm<E> {
    /**
     * Crea un algoritmo HeapSort privo di stato relativo alle sequenze da ordinare.
     * Ogni invocazione di {@link #sort(List)} opera sulla lista ricevuta.
     */
    private int totalCompare;
    public HeapSort() {
        // Nessuno stato da inizializzare: la sequenza è fornita a sort().
    }


    @Override
    public SortingAlgorithmResult<E> sort(List<E> l) {
        if(l == null) throw new NullPointerException("Lista da ordinare nulla");
        this.totalCompare = 0;
        int heapSize = l.size();
        for(int i = heapSize / 2 - 1; i >= 0; i--){
            int maxIndex = this.getMaxBetweenParentAndChild(l, heapSize, i);
            this.swap(l, i, maxIndex);
        }
        for(int i = heapSize - 1; i >= 0; i--){
            this.swap(l, 0, i);
            this.heapify(l, i, 0);
        }
        return new SortingAlgorithmResult<>(l, this.totalCompare);
    }

    @Override
    public String getName() {
        return "HeapSort";
    }

    private void heapify(List<E> l, int size, int i) {
        int maxIndex = this.getMaxBetweenParentAndChild(l, size, i);
        if(maxIndex != i){
            this.swap(l, i, maxIndex);
            this.heapify(l, size, maxIndex);
        }
    }

    private void swap(List<E> l, int i, int j) {
        E tmp = l.get(j);
        l.set(j, l.get(i));
        l.set(i, tmp);
    }

    /**
     * Ritorna l'indice che contiene l'elemento maggiore confrontando l'indice i con i suoi figli, se presenti.
     * @param i indice del nodo parent
     * @return l'indice contenente l'elemento massimo tra i, leftIndex(i) e rightIndex(i)
     */
    private int getMaxBetweenParentAndChild(List<E> l, int size, int i) {
        int current = i;
        if(this.leftIndex(i) < size){
            current = this.getMaxElement(l, current, this.leftIndex(i));
        }
        if(this.rightIndex(i) < size){
            current = this.getMaxElement(l, current, this.rightIndex(i));
        }
        return current;
    }

    /**
     * Ritorna l'indice che contiene l'elemento maggiore
     * @param i indice del primo elemento
     * @param j indice del secondo elemento
     * @return l'indice contenente l'elemento maggiore. Se i due elementi sono uguali, viene ritornato il primo indice
     */
    private int getMaxElement(List<E> l, int i, int j) {
        this.totalCompare++;
        return l.get(i).compareTo(l.get(j)) >= 0 ? i : j;
    }

    private int leftIndex(int i) {
        return 2*i+1;
    }

    /*
     * Funzione di comodo per calcolare l'indice del figlio destro del nodo in
     * posizione i. Si noti che la posizione 0 è significativa e contiene sempre
     * la radice dello heap.
     */
    private int rightIndex(int i) {
        return 2*(i+1);
    }

}
