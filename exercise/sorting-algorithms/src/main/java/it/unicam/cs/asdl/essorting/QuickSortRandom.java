/**
 * 
 */
package it.unicam.cs.asdl.essorting;

import java.util.List;
import java.util.Random;

/**
 * Implementazione del QuickSort con scelta della posizione del pivot scelta
 * randomicamente tra le disponibili. L'implementazione è in loco.
 * 
 * @author Template: Luca Tesei, Implementazione: collettiva
 * @param <E>
 *                il tipo degli elementi della sequenza da ordinare.
 *
 */
public class QuickSortRandom<E extends Comparable<E>>
        implements SortingAlgorithm<E> {

    private static final Random randomGenerator = new Random();
    private int totalCompare;
    @Override
    public SortingAlgorithmResult<E> sort(List<E> l) {
        if(l == null) throw new NullPointerException("Lista nulla");
        this.totalCompare = 0;
        this.quickSort(l, 0, l.size() - 1);
        return new SortingAlgorithmResult<>(l, this.totalCompare);
    }

    private void quickSort(List<E> l, int start, int end) {
        if(start >= end) return;
        int q = this.partition(l, start, end);
        this.quickSort(l, start, q - 1);
        this.quickSort(l, q + 1, end);
    }

    private int partition(List<E> l, int start, int end) {
        E pivot = this.getRandomPivot(l, start, end);
        int i = start - 1;
        for(int j = start; j < end; j++){
            if(l.get(j).compareTo(pivot) < 0){
                i++;
                this.swap(l, i, j);
            }
            this.totalCompare++;
        }
        this.swap(l, i+1, end);
        return i+1;
    }

    private E getRandomPivot(List<E> l, int start, int end) {
        int pivotIndex = randomGenerator.nextInt(end - start + 1) + start;
        this.swap(l, pivotIndex, end);
        return l.get(end);
    }

    private void swap(List<E> l, int i, int j) {
        E tmp = l.get(i);
        l.set(i, l.get(j));
        l.set(j, tmp);
    }

    @Override
    public String getName() {
        return "QuickSortRandom";
    }

}
