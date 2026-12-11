package scholarmatch.structures;

import scholarmatch.model.Applicant;

/** Custom linear-probing hash table with tombstones and geometric rehashing. */
public final class ApplicantHashTable {
    private static final Object DELETED = new Object();
    private Object[] keys = new Object[16];
    private Applicant[] values = new Applicant[16];
    private int size, used;
    public int size() { return size; }
    public double loadFactor() { return (double) used / keys.length; }
    public int capacity() { return keys.length; }

    public Applicant get(String rawKey) {
        String key = normalize(rawKey); int index = hash(key);
        for (int n=0;n<keys.length;n++,index=(index+1)%keys.length) {
            Object k=keys[index]; if (k==null) return null;
            if (k!=DELETED && key.equals(k)) return values[index];
        }
        return null;
    }
    public boolean containsKey(String key) { return get(key)!=null; }
    public void put(String rawKey, Applicant value) {
        String key=normalize(rawKey);
        if (value==null) throw new IllegalArgumentException("Applicant value is required.");
        if (get(key)!=null) throw new IllegalArgumentException("Applicant ID already exists: " + key);
        if ((double)(used+1)/keys.length >= 0.65) rehash();
        int index=hash(key), tombstone=-1;
        for (int n=0;n<keys.length;n++,index=(index+1)%keys.length) {
            if (keys[index]==DELETED && tombstone<0) tombstone=index;
            if (keys[index]==null) {
                int target=tombstone>=0?tombstone:index;
                if (tombstone<0) used++;
                keys[target]=key; values[target]=value; size++; return;
            }
        }
        rehash(); put(key,value);
    }
    public Applicant remove(String rawKey) {
        String key=normalize(rawKey); int index=hash(key);
        for (int n=0;n<keys.length;n++,index=(index+1)%keys.length) {
            Object k=keys[index]; if(k==null) return null;
            if(k!=DELETED && key.equals(k)) { Applicant old=values[index]; keys[index]=DELETED; values[index]=null; size--; return old; }
        }
        return null;
    }
    public void clear() { keys=new Object[16]; values=new Applicant[16]; size=0; used=0; }
    private void rehash() {
        Object[] oldKeys=keys; Applicant[] oldValues=values;
        keys=new Object[oldKeys.length*2]; values=new Applicant[keys.length]; size=0; used=0;
        for(int i=0;i<oldKeys.length;i++) if(oldKeys[i]!=null && oldKeys[i]!=DELETED) put((String)oldKeys[i],oldValues[i]);
    }
    private int hash(String key) { return (key.hashCode() & 0x7fffffff) % keys.length; }
    private String normalize(String key) { if(key==null || key.trim().isEmpty()) throw new IllegalArgumentException("Applicant ID is required."); return key.trim(); }
}
