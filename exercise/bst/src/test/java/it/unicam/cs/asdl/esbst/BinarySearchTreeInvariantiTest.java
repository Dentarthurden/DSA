package it.unicam.cs.asdl.esbst;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Test complementari al percorso di base: collegamenti parent, cancellazioni
 * difficili, correttezza rispetto all'ordinamento naturale e sequenze miste.
 * Ogni test esplicita l'invariante che un'implementazione deve conservare.
 */
class BinarySearchTreeInvariantiTest {

    /**
     * Una cancellazione di foglia modifica solo il collegamento dal padre:
     * la radice e il sottoalbero opposto non devono cambiare.
     */
    @Test void eliminaFoglia() {
        BinarySearchTree<Integer> t = tree(8, 4, 12, 2, 6, 10, 14);
        assertTrue(t.remove(2));
        assertEquals(Arrays.asList(4, 6, 8, 10, 12, 14), t.getOrderedLabels());
        assertEquals(6, t.size());
        checkLinks(t);
    }

    /**
     * Se il nodo eliminato ha un solo figlio, il figlio subentra e il suo
     * parent deve puntare al nonno. Qui eliminiamo un figlio della radice.
     */
    @Test void eliminaNodoConUnFiglio() {
        BinarySearchTree<Integer> t = tree(8, 4, 12, 2, 1);
        assertTrue(t.remove(4));
        assertEquals(Arrays.asList(1, 2, 8, 12), t.getOrderedLabels());
        assertEquals(Integer.valueOf(2), t.getRoot().getLeft().getLabel());
        assertEquals(t.getRoot(), t.getRoot().getLeft().getParent());
        checkLinks(t);
    }

    /**
     * Quando la radice ha un solo figlio, il rimpiazzo diventa radice e
     * deve avere parent == null; il BST può anche diventare vuoto.
     */
    @Test void eliminaRadiceConZeroOUnoFiglio() {
        BinarySearchTree<Integer> t = tree(10, 5);
        assertTrue(t.remove(10));
        assertNull(t.getRoot().getParent());
        assertEquals(Integer.valueOf(5), t.getRoot().getLabel());
        assertTrue(t.remove(5));
        assertTrue(t.isEmpty());
        assertEquals(-1, t.getHeight());
    }

    /**
     * Due figli: il successore non è figlio diretto e possiede a sua volta
     * un figlio destro. Tale figlio non deve andare perso nello scollegamento.
     */
    @Test void eliminaDueFigliSuccessoreProfondoConFiglioDestro() {
        BinarySearchTree<Integer> t = tree(50, 20, 90, 60, 110, 55, 70, 57);
        assertTrue(t.remove(50));
        assertEquals(Arrays.asList(20, 55, 57, 60, 70, 90, 110), t.getOrderedLabels());
        assertEquals(Integer.valueOf(55), t.getRoot().getLabel());
        checkLinks(t);
    }

    /** Il successore può essere figlio destro immediato del nodo eliminato. */
    @Test void eliminaDueFigliSuccessoreImmediato() {
        BinarySearchTree<Integer> t = tree(50, 30, 70, 80);
        assertTrue(t.remove(50));
        assertEquals(Arrays.asList(30, 70, 80), t.getOrderedLabels());
        checkLinks(t);
    }

    /**
     * Senza sottoalbero destro, il successore è il primo antenato da cui
     * si arriva risalendo lungo il figlio sinistro; simmetricamente per pred.
     */
    @Test void successorePredecessoreRisalgonoAttraversoPiuAntenati() {
        BinarySearchTree<Integer> t = tree(50, 20, 70, 10, 30, 25, 40, 35, 38);
        assertEquals(Integer.valueOf(50), t.getSuccessor(40));
        assertEquals(Integer.valueOf(20), t.getPredecessor(25));
        assertEquals(Integer.valueOf(30), t.getPredecessor(35));
        assertNull(t.getPredecessor(10));
        assertNull(t.getSuccessor(70));
        checkLinks(t);
    }

    /**
     * L'identita' delle chiavi va determinata tramite compareTo, anche se
     * equals di BigDecimal distingue 1.0 e 1.00.
     */
    @Test void confrontoNaturaleNonEquivaleSempreAEquals() {
        BinarySearchTree<BigDecimal> t = new BinarySearchTree<>();
        assertTrue(t.add(new BigDecimal("1.0")));
        assertFalse(t.add(new BigDecimal("1.00")));
        assertTrue(t.contains(new BigDecimal("1.000")));
        assertEquals(1, t.size());
        assertTrue(t.remove(new BigDecimal("1")));
        assertTrue(t.isEmpty());
    }

    /**
     * Il metodo addOrderedLabelsTo deve accodare senza eliminare o ordinare
     * gli elementi già presenti nella lista ricevuta.
     */
    @Test void visitaInOrderNonCancellaPrefissoEsistente() {
        BinarySearchTree<Integer> t = tree(4, 2, 7);
        List<Integer> l = new ArrayList<>(Arrays.asList(-99));
        t.addOrderedLabelsTo(l);
        assertEquals(Arrays.asList(-99, 2, 4, 7), l);
    }

    /**
     * Un BST normale non si bilancia: inserimenti crescenti creano una
     * catena di altezza n-1 (contrasto con la seconda parte AVL).
     */
    @Test void sequenzaCrescenteDegenera() {
        BinarySearchTree<Integer> t = new BinarySearchTree<>();
        for (int i = 0; i < 80; i++) t.add(i);
        assertEquals(79, t.getHeight());
        checkLinks(t);
    }

    /**
     * Confronto con TreeSet, che funge da oracolo funzionale indipendente.
     * Dopo inserimenti e cancellazioni verifichiamo la lista ordinata e i
     * collegamenti strutturali, non soltanto il valore di ritorno dei metodi.
     */
    @Test void operazioniCasualiControTreeSet() {
        Random random = new Random(20261203L);
        BinarySearchTree<Integer> t = new BinarySearchTree<>();
        TreeSet<Integer> oracle = new TreeSet<>();
        for (int step = 0; step < 850; step++) {
            int v = random.nextInt(130) - 65;
            if (random.nextBoolean()) assertEquals(oracle.add(v), t.add(v));
            else assertEquals(oracle.remove(v), t.remove(v));
            assertEquals(oracle.size(), t.size());
            assertEquals(new ArrayList<>(oracle), t.getOrderedLabels());
            checkLinks(t);
            if (!oracle.isEmpty()) {
                int p = oracle.first();
                assertEquals(oracle.higher(p), t.getSuccessor(p));
                int q = oracle.last();
                assertEquals(oracle.lower(q), t.getPredecessor(q));
            }
        }
    }

    private static BinarySearchTree<Integer> tree(int... values) {
        BinarySearchTree<Integer> t = new BinarySearchTree<>();
        for (int value : values) assertTrue(t.add(value));
        return t;
    }

    /**
     * Il riferimento al padre e i limiti BST devono valere in OGNI nodo.
     * IdentityHashMap rileva anche eventuali cicli dovuti a collegamenti errati.
     */
    private static <E extends Comparable<E>> void checkLinks(BinarySearchTree<E> t) {
        BinarySearchTree<E>.RecBST r = t.getRoot();
        if (r != null) assertNull(r.getParent());
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        assertEquals(t.size(), count(r, null, null, null, seen));
    }

    private static <E extends Comparable<E>> int count(
            BinarySearchTree<E>.RecBST node, BinarySearchTree<E>.RecBST parent,
            E lower, E upper, IdentityHashMap<Object, Boolean> seen) {
        if (node == null) return 0;
        assertFalse(seen.containsKey(node), "Ciclo o nodo condiviso");
        seen.put(node, Boolean.TRUE);
        assertEquals(parent, node.getParent());
        if (lower != null) assertTrue(node.getLabel().compareTo(lower) > 0);
        if (upper != null) assertTrue(node.getLabel().compareTo(upper) < 0);
        return 1 + count(node.getLeft(), node, lower, node.getLabel(), seen)
                + count(node.getRight(), node, node.getLabel(), upper, seen);
    }
}
