package org.nikhil.examples.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantReadWriteLock;

class SharedRWResource {

    private int data = 0;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock(true);

    public synchronized int read() {
        try {
            lock.readLock().lock();
            System.out.println(Thread.currentThread().getName() + " started READING");
            Thread.sleep(300);
            System.out.println(Thread.currentThread().getName() + " finished READING | value = " + data);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.readLock().unlock();
        }
        return data;
    }

    public synchronized void write(int value) {
        try {
            lock.writeLock().lock();
            System.out.println(Thread.currentThread().getName() + " started WRITING");
            Thread.sleep(300);
            data = value;
            System.out.println(Thread.currentThread().getName() + " finished WRITING | value = " + data);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.writeLock().unlock();
        }
    }
}

public class ReentrantReadWriteLockDemo {

    public static void main(String[] args) {
        SharedRWResource sharedRWResource = new SharedRWResource();
        ExecutorService executorService = Executors.newFixedThreadPool(10);

        // 4 reader threads
        for (int i = 1; i <= 6; i++) {
            executorService.submit(() -> {
                sharedRWResource.read();
            });
        }

        // 2 writer thread
        for (int i = 1; i <= 4; i++) {
            int value = i * 10;
            executorService.submit(() -> {
                sharedRWResource.write(value);
            });
        }

        executorService.shutdown();
    }
}

// Questions:
// 1. How does ReentrantReadWriteLock work internally to allow multiple readers and a single writer?
// Answer: ReentrantReadWriteLock maintains two separate locks: a read lock and a write lock. The read lock can be held by multiple threads simultaneously,
// allowing concurrent read access to the shared resource. The write lock is exclusive, meaning that only one thread can hold it at a time, preventing other
// threads from reading or writing while the write lock is held. Internally, it uses a queue to manage waiting threads and ensures that threads are granted
// access in the order they requested it, preventing starvation.

// 2. How does ReentrantReadWriteLock prevent starvation of threads waiting for access to the shared resource?
// Answer: ReentrantReadWriteLock prevents starvation by maintaining a FIFO (First In First Out) queue of waiting threads. When a thread requests access to the lock,
// it is added to the queue. Threads are granted access to the lock in the order they requested it, ensuring that no thread waits indefinitely while other threads
// continuously acquire and release the lock. Additionally, ReentrantReadWriteLock provides a fair mode, which can be enabled during construction, to further ensure
// that threads are granted access in the order they requested it, preventing starvation and ensuring fairness among threads.

// 3. What are some potential use cases for ReentrantReadWriteLock in concurrent programming?
// Answer: ReentrantReadWriteLock is useful in scenarios where there are frequent read operations and infrequent write operations on a shared resource.
// Some potential use cases include:
// - Caching: When multiple threads need to read from a cache, but only occasionally update it.
// - Configuration management: When multiple threads need to read configuration settings, but only occasionally update them.
// - Database access: When multiple threads need to read from a database, but only occasionally write to it.
// - Logging: When multiple threads need to read log files, but only occasionally write to them

// 4. How does ReentrantReadWriteLock handle fairness among threads requesting access to the lock?
// Answer: ReentrantReadWriteLock can be constructed in fair mode by passing true to its constructor. In fair mode, threads are granted access to the lock
// in the order they requested it, ensuring that no thread is starved while waiting for access. When a thread requests access to the lock, it is added to a FIFO queue,
// and threads are granted access in the order they requested it. This prevents scenarios where a thread may wait indefinitely while other threads continuously
// acquire and release the lock, ensuring fairness among threads. In non-fair mode, threads may acquire the lock out of order, which can lead to starvation of some
// threads if other threads continuously acquire and release the lock.
// By default, ReentrantReadWriteLock is constructed in non-fair mode, which may provide better performance in some scenarios, but can lead to starvation of threads.

// 5. How does ReentrantReadWriteLock compare to other synchronization mechanisms in Java, such as synchronized blocks or ReentrantLock?
// Answer: ReentrantReadWriteLock provides more fine-grained control over access to shared resources compared to synchronized blocks or ReentrantLock.
// Synchronized blocks and ReentrantLock provide exclusive access to a shared resource, meaning that only one thread can access the resource at a time.
// This can lead to contention and reduced performance in scenarios where there are frequent read operations and infrequent write operations.
// ReentrantReadWriteLock allows multiple threads to read from a shared resource concurrently while still ensuring that only one thread can write to it at a time.
// This can improve performance in scenarios where there are frequent read operations and infrequent write operations. Additionally, ReentrantReadWriteLock provides a fair mode, which can be enabled during construction, to ensure that threads are granted access in the order they requested it, preventing starvation and ensuring fairness among threads. However, ReentrantReadWriteLock is more complex to use than synchronized blocks or ReentrantLock, and may not be necessary in scenarios where there are infrequent read operations and frequent write operations. In such scenarios, synchronized blocks or ReentrantLock may provide better performance and simpler code.

// 6. What are some potential pitfalls or challenges when using ReentrantReadWriteLock in concurrent programming?
// Answer: Some potential pitfalls or challenges when using ReentrantReadWriteLock include:
// - Deadlocks: If a thread holds the write lock and attempts to acquire the read lock, it can lead to a deadlock situation where the thread is waiting for itself
// to release the write lock. To avoid this, threads should not attempt to acquire the read lock while holding the write lock
// - Starvation: If there are frequent write operations, threads waiting for the read lock may be starved and unable to acquire the lock. To avoid this,
// ReentrantReadWriteLock provides a fair mode, which can be enabled during construction, to ensure that threads are granted access in the order they requested it,
// preventing starvation and ensuring fairness among threads.
// - Complexity: ReentrantReadWriteLock is more complex to use than synchronized blocks or ReentrantLock, and may not be necessary in scenarios where there are
// infrequent read operations and frequent write operations. In such scenarios, synchronized blocks or ReentrantLock may provide better performance and simpler code.
