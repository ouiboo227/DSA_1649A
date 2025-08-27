package bookstore.dsa;

import java.util.Arrays;
import java.util.NoSuchElementException;

public class ArrayStack<T> implements StackADT<T> {
    private Object[] data = new Object[16];
    private int size = 0;

    @Override
    public void push(T item) {
        ensure(size + 1);
        data[size++] = item;
    }

    @Override
    public T pop() {
        if (size == 0) throw new NoSuchElementException("Stack empty");
        @SuppressWarnings("unchecked") T v = (T) data[--size];
        data[size] = null;
        return v;
    }

    @Override
    public T peek() {
        if (size == 0) throw new NoSuchElementException("Stack empty");
        @SuppressWarnings("unchecked") T v = (T) data[size - 1];
        return v;
    }

    @Override public boolean isEmpty() { return size == 0; }
    @Override public int size() { return size; }

    private void ensure(int cap) {
        if (cap > data.length) data = Arrays.copyOf(data, data.length << 1);
    }
}
