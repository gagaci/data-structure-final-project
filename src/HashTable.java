import java.util.ArrayList;
import java.util.List;

public class HashTable {
    private static final double MAX_LOAD = 0.75;

    private static class Entry {
        String key;
        int value;
        Entry next;

        Entry(String key, int value, Entry next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry[] buckets = new Entry[8];
    private int size = 0;

    public static int hash(String key, int capacity) {
        int sum = 0;
        for (char c : key.toCharArray()) {
            sum += c;
        }
        return sum % capacity;
    }

    public void put(String key, int value) {
        int i = hash(key, buckets.length);
        for (Entry e = buckets[i]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                e.value = value;
                return;
            }
        }
        buckets[i] = new Entry(key, value, buckets[i]);
        size++;
        if (loadFactor() > MAX_LOAD) {
            grow();
        }
    }

    public int get(String key) {
        for (Entry e = buckets[hash(key, buckets.length)]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                return e.value;
            }
        }
        return -1;
    }

    public boolean contains(String key) {
        return get(key) != -1;
    }

    public boolean remove(String key) {
        int i = hash(key, buckets.length);
        Entry before = null;
        for (Entry e = buckets[i]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                if (before == null) {
                    buckets[i] = e.next;
                } else {
                    before.next = e.next;
                }
                size--;
                return true;
            }
            before = e;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return buckets.length;
    }

    public double loadFactor() {
        return (double) size / buckets.length;
    }

    public int longestChain() {
        int longest = 0;
        for (Entry first : buckets) {
            int length = 0;
            for (Entry e = first; e != null; e = e.next) {
                length++;
            }
            longest = Math.max(longest, length);
        }
        return longest;
    }

    public List<String> keys() {
        List<String> keys = new ArrayList<>();
        for (Entry first : buckets) {
            for (Entry e = first; e != null; e = e.next) {
                keys.add(e.key);
            }
        }
        return keys;
    }

    private void grow() {
        Entry[] old = buckets;
        buckets = new Entry[old.length * 2];
        size = 0;
        for (Entry first : old) {
            for (Entry e = first; e != null; e = e.next) {
                put(e.key, e.value);
            }
        }
    }
}
