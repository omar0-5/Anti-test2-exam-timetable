package jo.examplanner.ds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * A binary min-heap stored in a list. The item that the comparator calls the
 * smallest is always at index 0. For the item at index i, the children are at
 * 2i+1 and 2i+2, and the parent is at (i-1)/2.
 *
 * Written by hand (not java.util.PriorityQueue) for the Data Structures part of the course.
 */
public class MinHeap<T> {

    private final List<T> items = new ArrayList<>();
    private final Comparator<T> order;

    public MinHeap(Comparator<T> order) {
        this.order = order;
    }

    public void add(T item) {
        items.add(item);
        siftUp(items.size() - 1);
    }

    public T peek() {
        if (items.isEmpty()) {
            throw new NoSuchElementException("The heap is empty");
        }
        return items.get(0);
    }

    /** Removes and returns the smallest item. */
    public T poll() {
        T smallest = peek();
        T last = items.remove(items.size() - 1);
        if (!items.isEmpty()) {
            items.set(0, last);
            siftDown(0);
        }
        return smallest;
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** The items in the order of the list (for tests and debugging). */
    public List<T> asList() {
        return new ArrayList<>(items);
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (order.compare(items.get(index), items.get(parent)) >= 0) {
                return;
            }
            swap(index, parent);
            index = parent;
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = left + 1;
            int smallest = index;
            if (left < items.size() && order.compare(items.get(left), items.get(smallest)) < 0) {
                smallest = left;
            }
            if (right < items.size() && order.compare(items.get(right), items.get(smallest)) < 0) {
                smallest = right;
            }
            if (smallest == index) {
                return;
            }
            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int a, int b) {
        T temporary = items.get(a);
        items.set(a, items.get(b));
        items.set(b, temporary);
    }
}
