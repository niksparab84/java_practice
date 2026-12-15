package org.nikhil.examples.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Design bounded blocking queue, leetcode problem: https://leetcode.com/problems/design-bounded-blocking-queue/
 * Implement a thread-safe bounded blocking queue that has the following methods:
 * BoundedBlockingQueue(int capacity) initializes the queue with a maximum capacity.
 * void enqueue(int element) adds an element to the queue. If the queue is full, the calling thread is blocked until the queue is no longer full.
 * int dequeue() removes and returns the head element of the queue. If the queue is empty, the calling thread is blocked until the queue is no longer empty.
 * int size() returns the number of elements currently in the queue.
 * Your implementation will be tested using multiple threads calling the enqueue and dequeue methods concurrently.
 * Please do not use built-in implementations of bounded blocking queue as this will not be accepted in an interview.
 * Example 1:
 * Input:
 * ["BoundedBlockingQueue","enqueue","enqueue","dequeue","dequeue","size"]
 * [[2],[1],[2],[],[],[]]
 * Output:
 * [null,null,null,1,2,0]
 * Explanation:
 * BoundedBlockingQueue queue = new BoundedBlockingQueue(2); // initialize the queue with capacity = 2
 * queue.enqueue(1); // The producer thread enqueues 1
 * queue.enqueue(2); // The producer thread enqueues 2
 * queue.dequeue(); // The consumer thread calls dequeue and returns 1
 * queue.dequeue(); // The consumer thread calls dequeue and returns 2
 * queue.size(); // return 0
 * Example 2:
 * Input:
 * ["BoundedBlockingQueue","enqueue","enqueue","enqueue","dequeue","dequeue","  size"]
 * [[3],[1],[2],[3],[],[],[]]
 * Output:
 * [null,null,null,null,1,2,1]
 * Explanation:
 * BoundedBlockingQueue queue = new BoundedBlockingQueue(3); // initialize the queue with capacity = 3
 * queue.enqueue(1); // The producer thread enqueues 1
 * queue.enqueue(2); // The producer thread enqueues 2
 * queue.enqueue(3); // The producer thread enqueues 3
 * queue.dequeue(); // The consumer thread calls dequeue and returns 1
 * queue.dequeue(); // The consumer thread calls dequeue and returns 2
 * queue.size(); // return 1
 * Constraints:
 * 1 <= capacity <= 1000
 */

class BoundedBlockingQueue {
    // Implement the bounded blocking queue using a circular array, two pointers (head and tail), and a count variable to keep track of the number of elements in the queue.
    // Use synchronized blocks and wait/notify to handle blocking behavior when the queue is full or empty.
    // The enqueue method will add an element to the tail of the queue, and the dequeue method will remove an element from the head of the queue.
    // The size method will return the current count of elements in the queue.

    private int[] queue;
    private int capacity;
    private int head;
    private int tail;
    private int count;

    public BoundedBlockingQueue(int capacity) {
        this.capacity = capacity;
        this.queue = new int[capacity];
        this.head = 0;
        this.tail = 0;
        this.count = 0;
    }

    public synchronized void enqueue(int element) throws InterruptedException {
        while (count == capacity) {
            wait();
        }
        queue[tail] = element;
        tail = (tail + 1) % capacity;
        count++;
        notifyAll();
    }

    public synchronized int dequeue() throws InterruptedException {
        while (count == 0) {
            wait();
        }
        int element = queue[head];
        head = (head + 1) % capacity;
        count--;
        notifyAll();
        return element;
    }

    public synchronized int size() {
        return count;
    }
}

public class BoundedBlockingQueueDemo {

    public static void main(String[] args) {
        BoundedBlockingQueue queue = new BoundedBlockingQueue(2);
        // Starting two threads
        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(() -> {
            try {
                queue.enqueue(1);
                System.out.println("Enqueued: 1");
                queue.enqueue(2);
                System.out.println("Enqueued: 2");
                queue.enqueue(3);
                System.out.println("Enqueued: 3");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        executor.submit(() -> {
            try {
                Thread.sleep(1000); // Ensure that the producer thread has time to enqueue elements
                System.out.println("Dequeued: " + queue.dequeue());
                System.out.println("Dequeued: " + queue.dequeue());
                System.out.println("Dequeued: " + queue.dequeue());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        executor.shutdown();
    }
}
