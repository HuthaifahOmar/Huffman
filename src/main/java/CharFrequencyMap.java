import java.util.Arrays;

/** Character frequency storage used by the supplied Huffman tree builder. */
public class CharFrequencyMap {
    private char[] keys;
    private int[] values;
    private int size;

    public CharFrequencyMap(int initialCapacity) {
        int capacity = Math.max(1, initialCapacity);
        keys = new char[capacity];
        values = new int[capacity];
    }

    public int size() {
        return size;
    }

    public char[] getKeys() {
        return Arrays.copyOf(keys, size);
    }

    public int[] getValues() {
        return Arrays.copyOf(values, size);
    }

    public void increment(char key) {
        int index = findIndex(key);

        if (index >= 0) {
            values[index]++;
            return;
        }

        put(key, 1);
    }

    public void put(char key, int value) {
        int index = findIndex(key);

        if (index >= 0) {
            values[index] = value;
            return;
        }

        ensureCapacity();
        keys[size] = key;
        values[size] = value;
        size++;
    }

    private int findIndex(char key) {
        for (
                int index = 0;
                index < size;
                index++) {
            if (keys[index] == key) {
                return index;
            }
        }

        return -1;
    }

    private void ensureCapacity() {
        if (size < keys.length) {
            return;
        }

        int newCapacity = keys.length * 2;
        keys = Arrays.copyOf(keys, newCapacity);
        values = Arrays.copyOf(values, newCapacity);
    }
}
