/**
 * 
 */
package it.unicam.cs.asdl.essorting;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Implementazione dell'algoritmo di Merge Sort integrata nel framework di
 * valutazione numerica. Non è richiesta l'implementazione in loco.
 * 
 * @author Template: Luca Tesei, Implementazione: collettiva
 *
 */
public class MergeSort<E extends Comparable<E>> implements SortingAlgorithm<E> {
    private int totalCompare;

    /** Ordina la lista secondo l'ordine naturale e restituisce la misura dei confronti.
     * La lista e' modificata in-place secondo il contratto di questa implementazione.
     * @param l lista da ordinare, non nulla
     * @return risultato contenente la lista e il numero di confronti
     * @throws NullPointerException se la lista e' nulla
     */
    @Override
    public SortingAlgorithmResult<E> sort(List<E> l) {
        if(l == null) throw new NullPointerException("Lista nulla");
        this.totalCompare = 0;
        this.mergeSort(l, 0, l.size() - 1);
        return new SortingAlgorithmResult<>(l, this.totalCompare);
    }

    private void mergeSort(List<E> l, int start, int end){
        if(start >= end) return;
        int middle = (start + end) / 2;
        this.mergeSort(l, start, middle);
        this.mergeSort(l, middle+1, end);
        this.merge(l, start, middle, end);
    }

    private void merge(List<E> l, int start, int middle, int end) {
        int leftSize = middle - start + 1;
        int rightSize = end - middle;
        List<E> left = new ArrayList<>(leftSize);
        List<E> right = new ArrayList<>(rightSize);
        for(int i = 0; i < leftSize; i++){
            left.add(l.get(start + i));
        }
        for(int i = 0; i < rightSize; i++){
            right.add(l.get(middle + 1 + i));
        }
        int i = 0;
        int j = 0;
        int k = start;
        while(i < leftSize && j < rightSize){
            if(left.get(i).compareTo(right.get(j)) <= 0){
                l.set(k, left.get(i++));
            }else{
                l.set(k, right.get(j++));
            }
            this.totalCompare++;
            k++;
        }
        while(i < leftSize){
            l.set(k++, left.get(i++));
        }
        while(j < rightSize){
            l.set(k++, right.get(j++));
        }
    }

    public String getName() {
        return "MergeSort";
    }
}
