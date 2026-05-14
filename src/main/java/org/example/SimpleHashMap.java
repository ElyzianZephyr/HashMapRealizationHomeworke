package org.example;

import java.util.Objects;

public class SimpleHashMap<K, V> {

    private static class Node<K, V> {
        final int hash;
        final K key;
        V value;
        Node<K, V> next;

        Node(int hash, K key, V value) {
            this.hash = hash;
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private static final int DEFAULT_INITIAL_CAPACITY = 16;
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;
    private static final int MAXIMUM_CAPACITY = 1 << 30;

    private Node<K, V>[] buckets;
    private int size;
    private int threshold;

    public SimpleHashMap() {
        // Ленивая инициализация: массив buckets создастся только при первом put().
        // Пока просто задаем базовый порог для первого расширения.
        this.threshold = (int) (DEFAULT_INITIAL_CAPACITY * DEFAULT_LOAD_FACTOR);
    }

    public void put(K key, V value) {
        if (buckets == null || buckets.length == 0) {
            resize();
        }

        int hash = hash(key);
        int index = getIndex(hash, buckets.length);
        Node<K, V> current = buckets[index];

        if (current == null) {
            buckets[index] = new Node<>(hash, key, value);
            if (++size > threshold) {
                resize();
            }
            return;
        }

        while (true) {
            if (current.hash == hash && Objects.equals(key, current.key)) {
                current.value = value;
                return;
            }

            if (current.next == null) {
                current.next = new Node<>(hash, key, value);
                if (++size > threshold) {
                    resize();
                }
                return;
            }

            current = current.next;
        }
    }

    public V get(K key) {
        if (buckets == null || buckets.length == 0) {
            return null;
        }

        int hash = hash(key);
        int index = getIndex(hash, buckets.length);
        Node<K, V> current = buckets[index];

        while (current != null) {
            if (current.hash == hash && Objects.equals(key, current.key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public V remove(K key) {
        if (buckets == null || buckets.length == 0) {
            return null;
        }

        int hash = hash(key);
        int index = getIndex(hash, buckets.length);
        Node<K, V> current = buckets[index];
        Node<K, V> prev = null;

        while (current != null) {
            if (current.hash == hash && Objects.equals(key, current.key)) {
                if (prev != null) {
                    prev.next = current.next;
                } else {
                    buckets[index] = current.next;
                }
                size--;
                return current.value;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        if (buckets == null || buckets.length == 0) {
            return false;
        }

        int hash = hash(key);
        int index = getIndex(hash, buckets.length);
        Node<K, V> current = buckets[index];

        while (current != null) {
            if (current.hash == hash && Objects.equals(key, current.key)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public boolean containsValue(V value) {
        if (buckets == null || buckets.length == 0) {
            return false;
        }

        for (Node<K, V> current : buckets) {
            while (current != null) {
                if (Objects.equals(value, current.value)) {
                    return true;
                }
                current = current.next;
            }
        }
        return false;
    }

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] oldBuckets = buckets;
        int oldCap = oldBuckets == null ? 0 : oldBuckets.length;

        if (oldCap >= MAXIMUM_CAPACITY) {
            threshold = Integer.MAX_VALUE;
            return;
        }

        int newCap = oldCap == 0 ? DEFAULT_INITIAL_CAPACITY : oldCap << 1;
        threshold = (int) (newCap * DEFAULT_LOAD_FACTOR);

        Node<K, V>[] newBuckets = (Node<K, V>[]) new Node[newCap];
        buckets = newBuckets;

        if (oldBuckets == null) {
            return;
        }

        for (int j = 0; j < oldCap; j++) {
            Node<K, V> e = oldBuckets[j];
            if (e != null) {
                oldBuckets[j] = null;

                if (e.next == null) {
                    newBuckets[e.hash & (newCap - 1)] = e;
                } else {
                    Node<K, V> loHead = null, loTail = null;
                    Node<K, V> hiHead = null, hiTail = null;
                    Node<K, V> next;

                    do {
                        next = e.next;
                        if ((e.hash & oldCap) == 0) {
                            if (loTail == null) {
                                loHead = e;
                            } else {
                                loTail.next = e;
                            }
                            loTail = e;
                        } else {
                            if (hiTail == null) {
                                hiHead = e;
                            } else {
                                hiTail.next = e;
                            }
                            hiTail = e;
                        }
                    } while ((e = next) != null);

                    if (loTail != null) {
                        loTail.next = null;
                        newBuckets[j] = loHead;
                    }
                    if (hiTail != null) {
                        hiTail.next = null;
                        newBuckets[j + oldCap] = hiHead;
                    }
                }
            }
        }
    }

    private int hash(K key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int getIndex(int hash, int length) {
        return hash & (length - 1);
    }
}
