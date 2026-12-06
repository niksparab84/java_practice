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
        counter.count++;
    }
}

public class CounterTaskDemo {

    public static void main(String[] args) {
        Counter counter = new Counter();

        Thread thread1 = new Thread(new CounterTask(counter));
        Thread thread2 = new Thread(new CounterTask(counter));
        thread1.start();
        thread2.start();
        System.out.println("Counter value: " + counter.count);
    }
}
