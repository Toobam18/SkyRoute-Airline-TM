package com.airline.ds;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom binary min-heap priority queue built from scratch.
 *
 * Each entry is a (weight, cityIndex) pair. The heap is ordered by weight
 * so the smallest-weight city is always at the top. This is the core data
 * structure that makes Dijkstra efficient — instead of scanning all cities
 * for the current best candidate (O(V)), we extract it in O(log V).
 *
 * Backed by an ArrayList. Parent of node i is at (i-1)/2.
 * Children of node i are at 2i+1 (left) and 2i+2 (right).
 *
 * Time complexities:
 *   push  — O(log n)   (bubbleUp)
 *   pop   — O(log n)   (bubbleDown)
 *   peek  — O(1)
 *   empty — O(1)
 */
public class MinHeap {

    private final List<double[]> heap;

    public MinHeap() {
        this.heap = new ArrayList<>();
    }

    /** Insert a new (weight, cityIndex) pair and restore heap order. */
    public void push(double weight, int cityIndex) {
        heap.add(new double[]{weight, cityIndex});
        bubbleUp(heap.size() - 1);
    }

    /** Remove and return the minimum element. */
    public double[] pop() {
        if (heap.isEmpty()) {
            throw new IllegalStateException("Cannot pop from empty heap");
        }
        double[] top = heap.get(0);
        double[] last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            bubbleDown(0);
        }
        return top;
    }

    /** Return the minimum element without removing it. */
    public double[] peek() {
        if (heap.isEmpty()) {
            throw new IllegalStateException("Cannot peek into empty heap");
        }
        return heap.get(0);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

    /**
     * Restore heap property upward after insertion.
     * Swaps the node with its parent while the node's weight is smaller.
     */
    private void bubbleUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (heap.get(parent)[0] <= heap.get(index)[0]) break;
            swap(parent, index);
            index = parent;
        }
    }

    /**
     * Restore heap property downward after removal.
     * Swaps the node with its smallest child while out of order.
     */
    private void bubbleDown(int index) {
        int n = heap.size();
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < n && heap.get(left)[0] < heap.get(smallest)[0]) {
                smallest = left;
            }
            if (right < n && heap.get(right)[0] < heap.get(smallest)[0]) {
                smallest = right;
            }
            if (smallest == index) break;

            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int i, int j) {
        double[] temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}
