package jo.examplanner.ds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

class MinHeapTest {

    @Test
    void pollGivesSortedOrder() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.<Integer>naturalOrder());
        for (int value : new int[] {5, 3, 8, 1, 9, 2}) {
            heap.add(value);
        }
        List<Integer> out = new ArrayList<>();
        while (!heap.isEmpty()) {
            out.add(heap.poll());
        }
        assertEquals(List.of(1, 2, 3, 5, 8, 9), out);
    }

    @Test
    void layoutAfterAdds() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.<Integer>naturalOrder());
        for (int value : new int[] {5, 3, 8, 1}) {
            heap.add(value);
        }
        assertEquals(List.of(1, 3, 8, 5), heap.asList());
    }

    @Test
    void emptyHeap() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.<Integer>naturalOrder());
        assertThrows(NoSuchElementException.class, heap::poll);
    }
}
