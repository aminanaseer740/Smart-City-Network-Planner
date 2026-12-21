package MetroGrid;
import java.util.*;

public class LocationDirectory {
    static class LocationEntry {
        String name;
        char type; // 'H' or 'N'
        int index;
        LocationEntry next;

        LocationEntry(String name, char type, int index) {
            this.name = name;
            this.type = type;
            this.index = index;
        }
    }

    private LocationEntry[] buckets;
    private int capacity;
    private int size;
    private int collisions;

    public LocationDirectory(int capacity) {
        this.capacity = capacity;
        this.buckets = new LocationEntry[capacity];
        this.size = 0;
        this.collisions = 0;
    }

    // Custom string hash function (polynomial rolling hash)
    private int hash(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = (31 * h + key.charAt(i)) % capacity;
        }
        return Math.abs(h);
    }

    public void insert(String name, char type, int index) {
        int idx = hash(name);
        LocationEntry head = buckets[idx];

        if (head != null) {
            LocationEntry curr = head;
            while (curr != null) {
                if (curr.name.equalsIgnoreCase(name)) {
                    curr.type = type;
                    curr.index = index;
                    return;
                }
                curr = curr.next;
            }
            collisions++;
        }

        LocationEntry newNode = new LocationEntry(name, type, index);
        newNode.next = head;
        buckets[idx] = newNode;
        size++;
    }

    public LocationEntry search(String name) {
        int idx = hash(name);
        LocationEntry curr = buckets[idx];
        while (curr != null) {
            if (curr.name.equalsIgnoreCase(name)) {
                return curr;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean delete(String name) {
        int idx = hash(name);
        LocationEntry curr = buckets[idx];
        LocationEntry prev = null;

        while (curr != null) {
            if (curr.name.equalsIgnoreCase(name)) {
                if (prev == null) buckets[idx] = curr.next;
                else prev.next = curr.next;
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public int getIndex(String name) {
        LocationEntry entry = search(name);
        return (entry != null) ? entry.index : -1;
    }

    public void displayHashTable() {
        System.out.println("\n--- Location Hash Table ---");
        for (int i = 0; i < capacity; i++) {
            System.out.print("Bucket [" + i + "]: ");
            LocationEntry curr = buckets[i];
            if (curr == null) {
                System.out.println("empty");
            } else {
                while (curr != null) {
                    System.out.print("[" + curr.name + " (" + curr.type + "), idx=" + curr.index + "] -> ");
                    curr = curr.next;
                }
                System.out.println("null");
            }
        }
        System.out.println("Total Locations: " + size);
        System.out.println("Collisions: " + collisions);
        System.out.printf("Load Factor: %.2f%n", (double) size / capacity);
    }
}