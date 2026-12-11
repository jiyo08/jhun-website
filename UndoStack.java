package scholarmatch.structures;

import java.util.NoSuchElementException;

/** Array-backed LIFO stack for deleted applicant recovery. */
public final class UndoStack<T> {
    private Object[] data=new Object[8]; private int size;
    public int size(){return size;} public boolean isEmpty(){return size==0;}
    public void push(T value){if(size==data.length){Object[] n=new Object[data.length*2];System.arraycopy(data,0,n,0,size);data=n;}data[size++]=value;}
    @SuppressWarnings("unchecked") public T peek(){if(isEmpty())throw new NoSuchElementException("There are no deleted records to restore.");return (T)data[size-1];}
    @SuppressWarnings("unchecked") public T pop(){T value=peek();data[--size]=null;return value;}
}
