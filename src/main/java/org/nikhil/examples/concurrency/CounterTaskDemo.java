package org.nikhil.examples.concurrency;

class Counter {
    //volatile int count = 0;
    int count = 0;
}

class CounterTask implements Runnable {
    Counter counter;
    int test = 0;

    CounterTask(Counter counter) {
        this.counter = counter;
    }

    @Override
    public void run() {
        for(int i =1; i <= 10000; i++) {
            //synchronized (counter) {
                counter.count++;
            //}
        }
    }
}

public class CounterTaskDemo {

    public static void main(String[] args) {
        Counter counter = new Counter();
        try {
            Thread thread1 = new Thread(new CounterTask(counter));
            Thread thread2 = new Thread(new CounterTask(counter));
            thread1.start();
            thread2.start();
            thread1.join();
            thread2.join();
            System.out.println("Counter value: " + counter.count);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

// What it was not working without join ?
// The join() method is used to wait for a thread to complete its execution before proceeding with the next line of code. In this case, if we don't use join(),
// the main thread may print the counter value before the other threads have finished incrementing it, leading to an incorrect result. By using join(), we ensure
// that the main thread waits for both threads to finish before printing the final counter value.

// What is the difference between volatile and synchronized ?
// The volatile keyword is used to indicate that a variable's value may be changed by multiple threads and it ensures that the value of the variable is always read
// from main memory, rather than from a thread's local cache. This means that when one thread updates the value of a volatile variable, other threads will see the
// updated value immediately. However, volatile does not provide atomicity or mutual exclusion, meaning that if multiple threads are updating the same volatile
// variable simultaneously, it can lead to race conditions. On the other hand, synchronized is used to provide mutual exclusion, ensuring that only one thread can
// access a synchronized block of code at a time. This prevents race conditions and ensures that shared resources are accessed in a thread-safe manner. However,
// synchronized can introduce performance overhead due to the locking mechanism, while volatile is generally faster since it does not involve locking. In summary,
// volatile is used for visibility of shared variables across threads, while synchronized is used for mutual exclusion and thread safety when accessing shared resources.

