package scholarmatch.structures;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Student-implemented resizable array; does not delegate storage to a Java collection. */
public final class DynamicArray<T> implements Iterable<T> {
    private Object[] elements = new Object[8];
    private int size;
    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public void add(T value) { ensureCapacity(size + 1); elements[size++] = value; }
    @SuppressWarnings("unchecked") public T get(int index) { check(index); return (T) elements[index]; }
    @SuppressWarnings("unchecked") public T removeAt(int index) {
        check(index); T old = (T) elements[index];
        int moved = size - index - 1;
        if (moved > 0) System.arraycopy(elements, index + 1, elements, index, moved);
        elements[--size] = null; return old;
    }
    public void clear() { for (int i=0;i<size;i++) elements[i]=null; size=0; }
    public int capacity() { return elements.length; }
    private void ensureCapacity(int needed) {
        if (needed <= elements.length) return;
        Object[] next = new Object[elements.length * 2];
        System.arraycopy(elements, 0, next, 0, size); elements = next;
    }
    private void check(int i) { if (i < 0 || i >= size) throw new IndexOutOfBoundsException("Index: " + i); }
    public List<T> snapshot() { List<T> out = new ArrayList<>(); for (T value : this) out.add(value); return out; }
    @Override public Iterator<T> iterator() {
        return new Iterator<T>() { int cursor; public boolean hasNext(){return cursor<size;} public T next(){return get(cursor++);} };
    }
}
