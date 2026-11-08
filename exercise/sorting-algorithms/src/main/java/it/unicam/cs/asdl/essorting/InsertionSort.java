package it.unicam.cs.asdl.essorting;

import java.util.List;

/**
 * Implementazione dell'algoritmo di Insertion Sort integrata nel framework di
 * valutazione numerica. L'implementazione è in loco.
 * 
 * @author Template: Luca Tesei, Implementazione: Collettiva
 *
 * @param <E>
 *                Una classe su cui sia definito un ordinamento naturale.
 */
public class InsertionSort<E extends Comparable<E>>
        implements SortingAlgorithm<E> {

    /** Ordina la lista secondo l'ordine naturale e restituisce la misura dei confronti.
     * La lista e' modificata in-place secondo il contratto di questa implementazione.
     * @param l lista da ordinare, non nulla
     * @return risultato contenente la lista e il numero di confronti
     * @throws NullPointerException se la lista e' nulla
     */
    @Override
    public SortingAlgorithmResult<E> sort(List<E> l) {
        if(l == null) throw new NullPointerException("Lista nulla");
        int totalCompare = 0;
        for(int i = 1; i < l.size(); i++){
            E current = l.get(i);
            int j = i - 1;
            while(j >= 0 && l.get(j).compareTo(current) >= 0){
                totalCompare++;
                l.set(j + 1, l.get(j));
                j--;
            }
            l.set(j + 1, current);
        }
        return new SortingAlgorithmResult<>(l, totalCompare);
    }

    public String getName() {
        return "InsertionSort";
    }
}
