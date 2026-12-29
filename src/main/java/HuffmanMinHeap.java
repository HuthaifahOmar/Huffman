//package com.example.huffmsnproject;

import java.util.Arrays;

public class HuffmanMinHeap {

    private static final int DEFAULT_CAPACITY = 16;

    private Node[] heap;
    private int size;

    HuffmanMinHeap(int initialCapacity) {
        this.heap = new Node[Math.max(DEFAULT_CAPACITY, initialCapacity)];
        this.size = 0;
    }

    int size() {
        return size;
    }

    void add(Node node) {
        if (size == heap.length) {
            heap = Arrays.copyOf(heap, heap.length * 2);
        }
        heap[size] = node;
        siftUp(size);
        size++;
    }

    Node poll() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        Node min = heap[0];
        size--;
        if (size > 0) {
            heap[0] = heap[size];
            heap[size] = null;
            siftDown(0);
        } else {
            heap[0] = null;
        }
        return min;
    }

    private void siftUp(int index) {
        Node target = heap[index];
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            Node parent = heap[parentIndex];
            if (target.compareTo(parent) >= 0) {
                break;
            }
            heap[index] = parent;
            index = parentIndex;
        }
        heap[index] = target;
    }

    private void siftDown(int index) {
        Node target = heap[index];
        int half = size / 2;
        while (index < half) {
            int childIndex = index * 2 + 1;
            Node child = heap[childIndex];
            int rightIndex = childIndex + 1;
            if (rightIndex < size && heap[rightIndex].compareTo(child) < 0) {
                childIndex = rightIndex;
                child = heap[childIndex];
            }
            if (target.compareTo(child) <= 0) {
                break;
            }
            heap[index] = child;
            index = childIndex;
        }
        heap[index] = target;
    }
}
