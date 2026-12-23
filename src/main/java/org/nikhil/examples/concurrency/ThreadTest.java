package org.nikhil.examples.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class Resource {
    public synchronized void test1() {
        System.out.println("Inside Test1 Method");
        try {
            Thread.sleep(5000);;

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public synchronized void test2() {
        System.out.println("Inside Test2 Method");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

class Task1 implements Runnable {
    private Resource resource;

    public Task1(Resource resource) { this.resource = resource; }

    @Override
    public void run() {
        resource.test1();
        resource.test2();
        System.out.println("Invoked Test2 Method from Task1");
    }
}

class Task2 implements Runnable {
    private Resource resource;

    public Task2(Resource resource) { this.resource = resource; }

    @Override
    public void run() {
        resource.test2();
        resource.test1();
        System.out.println("Invoked Test1 Method from Task2");
    }
}

public class ThreadTest {
    public static void main(String[] args) {
        Resource resource =  new Resource();
        ExecutorService executor = Executors.newFixedThreadPool(10);

        Thread t1 = new Thread(new Task1(resource));
        Thread t2 = new Thread(new Task2(resource));
        t1.start();
        t2.start();
    }
}

// why did methods test1 and test2 were able to invoke parallelly even though they are synchronized?
// Because test1 is synchronized on instance of Resource class and test2 is synchronized on class object of Resource class. So they are not blocking each other.
// Thread need to acquire lock on same object to block each other. here thread need to acquire lock on Resource instance for test1 and Resource class object for test2. So they are not blocking each other.

// What is the difference between Resource instance lock and Resource class object lock ?
//
