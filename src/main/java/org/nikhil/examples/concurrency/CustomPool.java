package org.nikhil.examples.concurrency;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

class Task implements Runnable {

    private int id;

    public Task(int id) {
        this.id = id;
    }

    @Override
    public void run() {
        System.out.println("Task " + id + " is running in thread " + Thread.currentThread().getName());
        try {
            Thread.sleep(1000); // Simulate some work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Task " + id + " is completed in thread " + Thread.currentThread().getName());
    }
}

class WorkerThread extends Thread {

    BlockingQueue<Task> queue;

    public WorkerThread(BlockingQueue<Task> queue, String name) {
        super(name);
        this.queue = queue;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Task task = queue.take(); // Take a task from the queue
                task.run(); // Execute the task
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break; // Exit the loop if interrupted
            }
        }
    }
}

public class CustomPool {

    private final int poolSize;
    private final BlockingQueue<Task> taskQueue;
    private final WorkerThread[] workers;

    public CustomPool(int poolSize) {
        this.poolSize = poolSize;
        this.workers = new WorkerThread[poolSize];
        this.taskQueue = new LinkedBlockingQueue<>();

        for (int i = 0; i < poolSize; i++) {
            workers[i] = new WorkerThread(taskQueue, "WorkerThread-" + i);
            workers[i].start();
        }
    }

    public void submit(Task task) {
        taskQueue.offer(task); // Add a task to the queue
    }

    public void shutdown() {
        for (int i = 0; i < poolSize; i++) {
            workers[i].interrupt(); // Interrupt each worker thread
        }
    }

    public static void main(String[] args) throws InterruptedException {
        CustomPool pool = new CustomPool(3); // Create a pool with 3 worker threads

        // Submit 10 tasks to the pool
        for (int i = 0; i < 10; i++) {
            pool.submit(new Task(i));
        }
        Thread.sleep(5000); // Wait for some time to let tasks complete
        pool.shutdown(); // Shutdown the thread pool
        System.out.println("Thread pool has been shut down.");
    }
}

// This implementation creates a custom thread pool with a specified number of worker threads. Each worker thread continuously takes tasks from a blocking queue
// and executes them. The main method demonstrates submitting multiple tasks to the pool for execution.
// Note: This is a basic implementation and does not include features like graceful shutdown, task rejection policies, or advanced error handling.
// In a production environment, consider using Java's built-in ExecutorService for a more robust and feature-rich thread pool implementation.
// The design pattern used in this code is the **Thread Pool** design pattern.
// The Thread Pool pattern is a concurrency design pattern that manages a pool of worker threads to execute tasks concurrently. It helps in reusing threads,
// reducing the overhead of thread creation and destruction and managing the number of concurrent threads efficiently.
// In this implementation, the `CustomPool` class creates a fixed number of worker threads that continuously take tasks from a blocking queue and execute them,
// demonstrating the core concept of the Thread Pool pattern.
// The Thread Pool pattern is particularly useful in scenarios where there are many short-lived tasks that need to be executed concurrently, as it allows for
// efficient resource management and improved performance.

// Interview questions related to Thread Pool design pattern may include:
// 1. What is a thread pool and why is it used?
// Answer: A thread pool is a collection of pre-instantiated reusable threads that can be used to execute tasks concurrently. It is used to manage the number
// of threads in an application, improve performance by reusing threads instead of creating new ones for each task and control resource usage by limiting
// the number of concurrent threads.
// 2. How does the Thread Pool pattern improve performance in concurrent applications?
// Answer: The Thread Pool pattern improves performance by reusing existing threads instead of creating new ones for each task, thus reducing the overhead
// of thread creation and destruction. It also helps in managing the number of concurrent threads, preventing resource exhaustion and improving overall
// system performance.
// 3. What are the advantages and disadvantages of using a thread pool?
// Answer: The advantages of using a thread pool include improved performance through thread reuse, better resource management, and easier control over
// the number of concurrent threads. The disadvantages may include increased complexity in managing and configuring the pool, potential for resource contention,
// and the need for careful tuning to achieve optimal performance.

// Real-life examples of the Thread Pool design pattern can be found in web servers, database connection pools, and task scheduling systems, where
// managing concurrent tasks efficiently is crucial for performance and scalability.

// LinkedBlockingQueue is a thread-safe implementation of the BlockingQueue interface that uses linked nodes to store elements. It allows for concurrent
// access by multiple threads, making it suitable for use in producer-consumer scenarios. In this implementation, the LinkedBlockingQueue is used to hold
// tasks submitted to the thread pool, allowing worker threads to safely take tasks from the queue and execute them concurrently.
// The blocking nature of the queue ensures that worker threads wait for tasks to become available if the queue is empty, preventing busy-waiting and
// improving resource utilization.
// LinkedBlockingQueue is used instead of ArrayBlockingQueue in this implementation because it provides an unbounded queue, allowing for a potentially unlimited
// number of tasks to be submitted to the pool without blocking the producer threads. This is particularly useful in scenarios where the number of tasks may vary
// significantly, as it allows for greater flexibility in handling varying workloads. Additionally, LinkedBlockingQueue provides better performance under high
// contention scenarios, as it uses separate locks for put and take operations, reducing contention between producer and consumer threads.
// why not use ArrayBlockingQueue in this implementation?
// Answer: ArrayBlockingQueue is a bounded blocking queue that uses a fixed-size array to store elements. While it can be used in a thread pool implementation,
// it has some limitations compared to LinkedBlockingQueue. One limitation is that it has a fixed capacity, which means that if the queue becomes full, producer threads
// will block until space becomes available. This can lead to potential bottlenecks in scenarios where the number of tasks may vary significantly. Additionally,
// ArrayBlockingQueue uses a single lock for both put and take operations, which can lead to increased contention between producer and consumer threads under high load.
// In contrast, LinkedBlockingQueue provides an unbounded queue with separate locks for put and take operations, allowing for better performance and flexibility in
// handling varying workloads.
// In summary, LinkedBlockingQueue is used in this implementation because it provides an unbounded queue with better performance under high contention scenarios,
// making it more suitable for a thread pool implementation that needs to handle varying workloads efficiently.

// What is Thread Interrupt ?
// Answer: Thread interrupt is a mechanism in Java that allows one thread to signal another thread that it should stop what it is doing and do something else.
// When a thread is interrupted, it sets an internal flag that indicates that the thread has been interrupted. The interrupted thread can then check this flag
// and respond accordingly, such as by stopping its execution or throwing an InterruptedException. Thread interrupt is commonly used to gracefully stop a thread
// that is performing a long-running operation or waiting for a resource, allowing for better control over thread execution and resource management in
// concurrent applications.

// Interrupt is a way to politely ask a thread to stop what it is doing and do something else. It is a cooperative mechanism, meaning that the interrupted
// thread must check for the interrupt and respond accordingly. When a thread is interrupted, it sets an internal flag that indicates that the thread has
// been interrupted. The interrupted thread can then check this flag and respond accordingly, such as by stopping its execution or throwing an
// InterruptedException. This allows for better control over thread execution and resource management in concurrent applications, as it allows threads
// to be stopped gracefully without abruptly terminating them, which can lead to resource leaks or inconsistent state.

// How to interrupt a thread in Java?
// Answer: In Java, you can interrupt a thread by calling the `interrupt()` method on the thread instance. This sets the interrupt flag for the thread,
// indicating that it has been interrupted.
// whenever a thread is interupted it will throw InterruptedException if it is in a waiting or sleeping state. If the thread is not in a waiting or sleeping state,
// it can check the interrupt status using the `isInterrupted()` method and respond accordingly.
// In case the thread is waiting on sleep/wait/join or BlockingQueue.take() it will throw InterruptedException and the thread can handle it in catch block.
// The interrupted thread can then check this flag and respond accordingly,
// such as by stopping its execution or throwing an InterruptedException. This allows for better control over thread execution and resource management
// in concurrent applications, as it allows threads to be stopped gracefully without abruptly terminating them, which can lead to resource leaks or inconsistent state.
// Example:
// Thread thread = new Thread(() -> {
//    while (!Thread.currentThread().isInterrupted()) {
        // Perform some work
//    }
// });
// thread.start();
// // Interrupt the thread
// thread.interrupt();

