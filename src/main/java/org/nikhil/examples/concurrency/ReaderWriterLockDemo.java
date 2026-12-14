package org.nikhil.examples.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The rules of Reader-Writer problem are:
 * 1. Multiple readers can read the data simultaneously.
 * 2. Only one writer can write the data at a time.
 * 3. If a writer is writing the data, no reader can read the data.
 * 4. If a reader is reading the data, no writer can write the data.
 * 5. If a writer is waiting to write the data, no new reader can read the data until the writer has finished writing.
 * 6. If a reader is reading the data, no new writer can write the data until the reader has finished reading.
 * 7. If a writer is writing the data, no new reader can read the data until the writer has finished writing.
 * 8 Two writers cannot write the data simultaneously.
 */

class SharedResource {
    private int data = 0;
    private final customReadWriteLock customReadWriteLock = new customReadWriteLock();

    public synchronized int read() {
        try {
            customReadWriteLock.lockRead();
            System.out.println(Thread.currentThread().getName() + " started READING");
            Thread.sleep(100);
            System.out.println(Thread.currentThread().getName() + " finished READING | value = " + data);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            customReadWriteLock.unlockRead();
        }
        return data;
    }

    public synchronized void write(int value) {
        try {
            customReadWriteLock.lockWrite();
            System.out.println(Thread.currentThread().getName() + " started WRITING");
            Thread.sleep(100);
            data = value;
            System.out.println(Thread.currentThread().getName() + " finished WRITING | value = " + value);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            customReadWriteLock.unlockWrite();
        }
    }
}

class customReadWriteLock {

    private int readers = 0;
    private boolean writerActive = false;
    private int waitingWriters = 0;

    // lockRead - method - called by a reader before reading
    public synchronized void lockRead() throws InterruptedException {
        // wait as long as writer is active
        while (writerActive || waitingWriters > 0) {
            wait();
        }
        readers++; // register this reader as active
    }

    // unlockRead - called by a reader after reading
    public synchronized void unlockRead() {
        readers--;
        if(readers == 0) {
            notifyAll();  // last reader leaving - wake up any waiting writer
        }
    }

    // lockWrite - called by a writer before writing
    public synchronized void lockWrite() throws InterruptedException {
        waitingWriters++;
        try {
            // wait as long as ANY reader is active OR another writer is active
            while (readers > 0 || writerActive) {
                wait();
            }
        } finally {
            waitingWriters--;
        }
        writerActive = true;
    }

    // unlockWrite - called by a writer after writing
    public synchronized void unlockWrite() {
        writerActive = false;
        notifyAll();    // wake up all waiting readers and writers
    }
}

public class ReaderWriterLockDemo {

    public static void main(String[] args) throws InterruptedException {
        SharedResource sharedResource = new SharedResource();
        ExecutorService executorService = Executors.newFixedThreadPool(5);

        // 4 Reader threads
        for(int i = 1; i <= 4; i++) {
            executorService.submit(() -> {
                sharedResource.read();
            });
        }

        // 1 writer thread
        executorService.submit(() -> {
            sharedResource.write(1);
        });

        executorService.shutdown();
    }
}

// Synchronized keyword is used to ensure that only one thread can access the read or write method at a time.
// This prevents race conditions and ensures data consistency.
// It uses intrinsic locks (also known as monitor locks) to achieve mutual exclusion. When a thread enters a synchronized method,
// it acquires the lock for that object,
// preventing other threads from entering any synchronized method of that object until the lock is released.
// Here while executing the read method, thread will acquire the lock on the sharedResource object and no other thread can access the read or write method
// until the lock is released. Similarly, while executing the write method, thread will acquire the lock on the sharedResource object and no other thread
// can access the read or write method until the lock is released.
// Note: This implementation does not differentiate between readers and writers. It simply allows one thread to access the shared resource at a time,
// regardless of whether it is reading or writing. In a more complex implementation, you might want to allow multiple readers to access the resource
// simultaneously while still ensuring that only one writer can access it at a time.

// Lock Mode: Exclusive Lock (Write Lock) - Only one thread can acquire the lock at a time, preventing other threads from accessing the shared resource
// until the lock is released.
// Lock Mode: Shared Lock (Read Lock) - Multiple threads can acquire the lock simultaneously, allowing them to read the shared resource concurrently.
// However, if a thread holds a write lock, no other thread can acquire a read or write lock until the write lock is released.

// Here ReentrantReadWriteLock can be used to implement the Reader-Writer problem more efficiently, allowing multiple readers to access the shared resource
// concurrently while still ensuring that only one writer can access it at a time.
// It internally has FIFO (First In First Out) queue to manage the waiting threads, ensuring that threads are granted access in the order they requested it.
// ReentrantReadWriteLock provides two locks: a read lock and a write lock. The read lock can be held by multiple threads simultaneously,
// while the write lock is exclusive and can only be held by one thread at a time.
// It solves the problem of starvation, where a thread may be waiting indefinitely to acquire a lock if other threads are constantly acquiring and releasing the lock.
// It also provides a fair mode, where threads are granted access in the order they requested it, preventing starvation and ensuring fairness among threads.

