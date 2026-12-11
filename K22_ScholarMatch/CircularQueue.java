package scholarmatch.structures;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** Expandable array-backed FIFO queue. */
public final class CircularQueue<T> {
    private Object[] data = new Object[8]; private int head, size;
    public int size(){return size;} public boolean isEmpty(){return size==0;} public int capacity(){return data.length;}
    public void enqueue(T value){ if(size==data.length) grow(); data[(head+size)%data.length]=value; size++; }
    @SuppressWarnings("unchecked") public T dequeue(){ if(isEmpty()) throw new NoSuchElementException("The processing queue is empty."); T value=(T)data[head]; data[head]=null; head=(head+1)%data.length; size--; return value; }
    public List<T> snapshot(){ List<T> out=new ArrayList<>(); for(int i=0;i<size;i++) out.add(elementAt(i)); return out; }
    @SuppressWarnings("unchecked") private T elementAt(int i){return (T)data[(head+i)%data.length];}
    private void grow(){Object[] next=new Object[data.length*2]; for(int i=0;i<size;i++) next[i]=elementAt(i); data=next; head=0;}
}
