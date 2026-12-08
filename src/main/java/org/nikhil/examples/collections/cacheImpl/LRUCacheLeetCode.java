package org.nikhil.examples.collections.cacheImpl;

import java.util.HashMap;
import java.util.Map;

/**
 * https://leetcode.com/problems/lru-cache/description/
 * Implement a data structure that follows the constraints of a Least Recently Used (LRU) cache.
 * Implement the LRUCache class:
 * LRUCache(int capacity) Initialize the LRU cache with positive size capacity.
 * int get(int key) Return the value of the key if the key exists, otherwise return -1.
 * void put(int key, int value) Update the value of the key if the key exists. Otherwise, add the key-value pair to the cache. If the number of keys exceeds the capacity from this operation, evict the least recently used key.
 * The functions get and put must each run in O(1) average time complexity.
 *
 * Implement LRU cache using doubly linked list and hash map. The doubly linked list will store the order of the keys, and the hash map will store the key-value pairs. When we access a key, we will move it to the front of the list. When we need to evict a key, we will remove the key from the end of the list. This way, we can achieve O(1) time complexity for get and put operations.
 * Example 1:
 * Input:
 * ["LRUCache", "put", "put", "get", "put", "get", "put", "get", "get", "get"]
 * [[2], [1, 1], [2, 2], [1], [3, 3], [2], [4, 4], [1], [3], [4]]
 * Output:
 * [null, null, null, 1, null, -1, null, -1, 3, 4]
 * Explanation
 * LRUCache lRUCache = new LRUCache(2);
 * lRUCache.put(1, 1); // cache is {1=1}
 * lRUCache.put(2, 2); // cache is {1=1, 2=2}
 * lRUCache.get(1);    // return 1
 * lRUCache.put(3, 3); // LRU key was 2, evicts key 2, cache is {1=1, 3=3}
 * lRUCache.get(2);    // returns -1 (not found)
 * lRUCache.put(4, 4); // LRU key was 1, evicts key 1, cache is {4=4, 3=3}
 * lRUCache.get(1);    // return -1 (not found)
 * lRUCache.get(3);    // return 3
 * lRUCache.get(4);    // return 4
 */
public class LRUCacheLeetCode {

    private static class Node {
        int key;
        int value;
        Node prev;
        Node next;

        public Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<Integer, Node> cache;
    private final Node head;
    private final Node tail;

    public LRUCacheLeetCode(int capacity) {
        if(capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive integer");
        }
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.head = new Node(0, 0);
        this.tail = new Node(0, 0);
        this.head.next = this.tail;
        this.tail.prev = this.head;
    }

    //Linked list helper methods
    private void remove(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void addToFront(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    public int get(int key) {
        Node node = cache.get(key);
        if (node == null) {
            return -1;
        }
        remove(node);
        addToFront(node);
        return node.value;
    }

    public void put(int key, int value) {
        Node node = cache.get(key);
        if (node == null) {
            if (cache.size() == capacity) {
                Node lastNode = tail.prev;
                remove(lastNode);
                cache.remove(lastNode.key);
            }
            Node newNode = new Node(key, value);
            cache.put(key, newNode);
            addToFront(newNode);
        } else {
            node.value = value;
            remove(node);
            addToFront(node);
        }
    }

    public static void main(String[] args) {
        LRUCacheLeetCode lruCache = new LRUCacheLeetCode(2);
        System.out.println(lruCache);

        lruCache.put(1, 1);
        lruCache.put(2, 2);
        System.out.println(lruCache);

        System.out.println("get(1) => " + lruCache.get(1));
        System.out.println(lruCache);

        lruCache.put(3, 3);
        System.out.println(lruCache);

        System.out.println("get(2) => " + lruCache.get(2));
        System.out.println(lruCache);

        lruCache.put(4, 4);
        System.out.println(lruCache);

        System.out.println("get(1) => " + lruCache.get(1));
        System.out.println("get(3) => " + lruCache.get(3));
        System.out.println("get(4) => " + lruCache.get(4));
    }
}

/**
 * Your LRUCache object will be instantiated and called as such:
 * LRUCacheLeetCode obj = new LRUCacheLeetCode(capacity);
 * int param_1 = obj.get(key);
 * obj.put(key,value);
 */
