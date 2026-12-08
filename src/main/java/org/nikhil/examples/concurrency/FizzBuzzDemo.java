package org.nikhil.examples.concurrency;

// Implement FizzBuzz using multiple threads. Each thread will be responsible for printing a specific part of the FizzBuzz sequence.
public class FizzBuzzDemo {

    private int counter = 1;
    private final int limit;

    public FizzBuzzDemo(int limit) {
        this.limit = limit;
    }

    public void fizz() throws InterruptedException {
        while(true) {
            synchronized (this) {
                while(counter <= limit && !(counter % 3 == 0 || counter % 5 != 0 )) {
                    wait();
                }
                if(counter > limit) {
                    break;
                }
                System.out.println("Fizz printed by " + Thread.currentThread().getName());
                counter++;
                notifyAll();
            }
        }
    }

    public void buzz() throws InterruptedException {
        while(true) {
            synchronized (this) {
                while(counter <= limit && !(counter % 5 == 0 || counter % 3 != 0 )) {
                    wait();
                }
                if(counter > limit) {
                    break;
                }
                System.out.println("Buzz printed by " + Thread.currentThread().getName());
                counter++;
                notifyAll();
            }
        }
    }

    public void fizzbuzz() throws InterruptedException {
        while(true) {
            synchronized (this) {
                while(counter <= limit && !(counter % 3 == 0 && counter % 5 == 0)) {
                    wait();
                }
                if(counter > limit) {
                    break;
                }
                System.out.println("FizzBuzz printed by " + Thread.currentThread().getName());
                counter++;
                notifyAll();
            }
        }
    }

}
