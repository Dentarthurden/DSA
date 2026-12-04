package it.unicam.cs.asdl.esbst;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Classe di test JUnit per la classe BinarySearchTree
 * 
 * @author Daniele Marchei
 *
 */
class BinarySearchTreeTest {

	/** Costruire un singleton con chiave non nulla deve essere valido. */
	@Test
	void testBinarySearchTreeShouldNotThrow() {
		BinarySearchTree<Integer> bst = null;
		assertDoesNotThrow(() -> {
			new BinarySearchTree<>(42);
		});
	}
	
	/** Una chiave null non è ammissibile nella radice. */
	@Test
	void testBinarySearchTreeShouldThrow() {
		BinarySearchTree<Integer> bst = null;
		assertThrows(NullPointerException.class, () -> {
			new BinarySearchTree<>(null);
		});
	}

	/** La radice di un albero appena creato senza argomenti è null. */
	@Test
	void testIsEmpty() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertTrue(bst.isEmpty());
	}
	
	/** Il primo inserimento crea la radice e rende false isEmpty. */
	@Test
	void testIsNotEmpty() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(42);
		assertFalse(bst.isEmpty());
	}

	/** Il BST vuoto contiene zero nodi. */
	@Test
	void testSize0() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertEquals(bst.size(), 0);
	}
	
	/** Un singleton contiene esattamente un nodo. */
	@Test
	void testSize1() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(42);
		assertEquals(bst.size(), 1);
	}
	
	/** Ogni chiave distinta incrementa la dimensione di uno. */
	@Test
	void testSize100() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		for(int i = 0; i < 100; i++)
			bst.add(i);
		assertEquals(bst.size(), 100);
	}

	/** Svuotare un albero già vuoto è lecito. */
	@Test
	void testClearEmpty() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.clear();
		assertTrue(bst.isEmpty());
	}
	
	/** clear elimina tutti i collegamenti raggiungibili dalla radice. */
	@Test
	void testClearFull() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		for(int i = 0; i < 100; i++)
			bst.add(i);
		bst.clear();
		assertTrue(bst.isEmpty());
	}

	/** Con inserimenti crescenti il BST si degenera in una catena. */
	@Test
	void testGetHeightSorted() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		for(int i = 0; i < 100; i ++)
			bst.add(i);
		
		int h = bst.getHeight();
		assertEquals(h, 99);
	}
	
	/** Altezza convenzionale dell'albero vuoto: -1. */
	@Test
	void testGetHeight0() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		int h = bst.getHeight();
		assertEquals(h, -1);
	}
	
	/** Una sola foglia ha altezza 0 (numero di archi). */
	@Test
	void testGetHeight1() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(42);
		int h = bst.getHeight();
		assertEquals(h, 0);
	}
	
	/** L'altezza segue il cammino radice-foglia più lungo. */
	@Test
	void testGetHeight7() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		int h = bst.getHeight();
		assertEquals(h, 3);
	}

	/** La visita simmetrica visita sinistra, radice e destra. */
	@Test
	void testAddOrderedLabelsTo() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		List<Integer> labels = new ArrayList<Integer>();
		bst.addOrderedLabelsTo(labels);
		List<Integer> true_labels = Arrays.asList(new Integer[] {1,2,3,4,5,6,7});
		assertEquals(labels, true_labels);
	}
	
	/** La lista destinataria della visita non puoò essere null. */
	@Test
	void testAddOrderedLabelsToShouldThrow() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertThrows(NullPointerException.class, () -> {
			bst.addOrderedLabelsTo(null);
		});
	}

	/** La nuova lista deve avere le etichette in ordine crescente. */
	@Test
	void testGetOrderedLabels() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		List<Integer> labels = bst.getOrderedLabels();
		List<Integer> true_labels = Arrays.asList(new Integer[] {1,2,3,4,5,6,7});
		assertEquals(labels, true_labels);
	}
	
	/** Una visita in-order su BST vuoto produce una lista vuota. */
	@Test
	void testGetOrderedLabelsEmpty() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		List<Integer> labels = bst.getOrderedLabels();
		List<Integer> true_labels = new ArrayList<>();
		assertEquals(labels, true_labels);
	}

	/** La ricerca deve seguire un solo ramo ad ogni confronto. */
	@Test
	void testContains() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertTrue(bst.contains(5));
	}
	
	/** Una chiave assente non deve essere dichiarata presente. */
	@Test
	void testNotContains() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertFalse(bst.contains(42));
	}
	
	/** La ricerca di null è vietata dal contratto. */
	@Test
	void testContainsShouldThrow() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertThrows(NullPointerException.class, () -> {
			bst.contains(null);
		});
	}

	/** Il minimo si trova sul cammino tutto a sinistra. */
	@Test
	void testGetMin() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		int min = bst.getMin();
		assertEquals(min, 1);
	}
	
	/** Il minimo del BST vuoto non esiste: restituisce null. */
	@Test
	void testGetMinEmpty() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertNull(bst.getMin());
	}

	/** Il massimo si trova sul cammino tutto a destra. */
	@Test
	void testGetMax() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		int min = bst.getMax();
		assertEquals(min, 7);
	}
	
	/** Il massimo del BST vuoto non esiste: restituisce null. */
	@Test
	void testGetMaxEmpty() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertNull(bst.getMax());
	}


	/** Il successore immediato segue l'ordine della visita simmetrica. */
	@Test
	void testGetSuccessor() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		int succ = bst.getSuccessor(3);
		assertEquals(succ, 4);
	}
	
	/** La chiave richiesta deve essere presente nell'albero. */
	@Test
	void testGetSuccessorEmpty() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertThrows(IllegalArgumentException.class, () -> {
			bst.getSuccessor(3);
		});
	}
	
	/** Una chiave assente non ha un successore definito nella API. */
	@Test
	void testGetSuccessorNotExists() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertThrows(IllegalArgumentException.class, () -> {
			bst.getSuccessor(42);
		});
	}
	
	/** Non è ammesso il valore null come argomento. */
	@Test
	void testGetSuccessorNull() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertThrows(NullPointerException.class, () -> {
			bst.getSuccessor(null);
		});
	}

	/** Il predecessore immediato segue la visita simmetrica inversa. */
	@Test
	void testGetPredecessor() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		int pred = bst.getPredecessor(6);
		assertEquals(pred, 5);
	}
	
	/** La chiave richiesta deve appartenere al BST. */
	@Test
	void testGetPredecessorEmpty() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertThrows(IllegalArgumentException.class, () -> {
			bst.getPredecessor(3);
		});
	}
	
	/** Una chiave assente non ha un predecessore definito nella API. */
	@Test
	void testGetPredecessorNotExists() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertThrows(IllegalArgumentException.class, () -> {
			bst.getPredecessor(42);
		});
	}
	
	/** L'argomento null è vietato. */
	@Test
	void testGetPredecessorNull() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertThrows(NullPointerException.class, () -> {
			bst.getPredecessor(null);
		});
	}

	/** Un elemento nuovo produce un inserimento riuscito. */
	@Test
	void testAdd() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertTrue(bst.add(2));
	}
	
	/** Un duplicato non crea un secondo nodo. */
	@Test
	void testAddAlreadyThere() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		assertFalse(bst.add(2));
	}
	
	/** Non si possono inserire chiavi null. */
	@Test
	void testAddNull() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertThrows(NullPointerException.class, () -> {
			bst.add(null);
		});
	}

	/** Cancellando l'unico nodo si ottiene un BST vuoto. */
	@Test
	void testRemove() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(42);
		assertTrue(bst.remove(42));
	}
	
	/** La cancellazione di una chiave assente restituisce false. */
	@Test
	void testAddNotPresent() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertFalse(bst.remove(2));
	}
	
	/** La cancellazione di null viola il contratto. */
	@Test
	void testRemoveNull() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		assertThrows(NullPointerException.class, () -> {
			bst.remove(null);
		});
	}
	
	/** L'accesso protetto alla radice consente la verifica strutturale. */
	@Test
	void testGetRoot() {
		BinarySearchTree<Integer> bst = new BinarySearchTree<Integer>();
		bst.add(2);
		bst.add(5);
		bst.add(7);
		bst.add(1);
		bst.add(3);
		bst.add(4);
		bst.add(6);
		assertEquals((Integer) 2, bst.getRoot().getLabel());
	}
	
	

}
