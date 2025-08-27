package bookstore.dsa;

import java.util.NoSuchElementException;

/** Singly linked list FIFO queue. */
public class LinkedQueue<T> implements QueueADT<T> {
    private static class Node<E> { E v; Node<E> next; Node(E v){this.v=v;} }
    private Node<T> head, tail;
    private int size;

    @Override
    public void enqueue(T item) {
        Node<T> n = new Node<>(item);
        if (tail == null) head = tail = n;
        else { tail.next = n; tail = n; }
        size++;
    }

    @Override
    public T dequeue() {
        if (head == null) throw new NoSuchElementException("Queue empty");
        T v = head.v;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return v;
    }

    @Override
    public T peek() {
        if (head == null) throw new NoSuchElementException("Queue empty");
        return head.v;
    }

    @Override public boolean isEmpty() { return size == 0; }
    @Override public int size() { return size; }
}
