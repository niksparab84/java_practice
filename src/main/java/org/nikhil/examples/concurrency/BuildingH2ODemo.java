package org.nikhil.examples.concurrency;

/**
 * https://leetcode.com/problems/building-h2o/description/
 * * Building H2O * *
 * There are two kinds of threads, oxygen and hydrogen. Your goal is to group these threads to form water molecules. There is a barrier where each thread has to wait until a complete molecule can be formed. Hydrogen and oxygen threads will be given releaseHydrogen and releaseOxygen methods respectively, which will allow them to pass the barrier. These threads should pass the barrier in groups of three, and they must be able to bond in the following way:
 * For every one oxygen thread, there must be two hydrogen threads. That is, to create a water molecule, we need to have two hydrogen threads and one oxygen thread.
 * You must guarantee that all the threads from one molecule bond before any other threads from the next molecule do. In other words, if an oxygen thread and a hydrogen thread are both waiting at the barrier, they must not be released until there are two hydrogen threads and one oxygen thread to form a water molecule.
 * Write synchronization code for oxygen and hydrogen molecules that enforces these constraints.
 * The input is given in the form of a string where 'H' represents a hydrogen thread and 'O' represents an oxygen thread. You do not have to worry about the input/output format, as it is handled automatically by the testing framework.
 * Example 1:
 * Input: "HOH"
 * Output: "HHO"
 * Explanation: The threads can be released in this order: "HHO", "HOH", or "OHH".
 * Example 2:
 * Input: "OOHHHH"
 * Output: "HHOHHO"
 * Explanation: The threads can be released in this order: "HHOHHO", "HOHHOH", or "OHHHOH".
 * Note:
 * The total length of the input string will be 3n, where 1 ≤ n ≤ 50.
 * The input string will only contain 'H' or 'O' characters.
 */

class H2O {

    private int hydrogenCount = 0;
    private final Object lock = new Object();

    public H2O() {

    }

    public void hydrogen(Runnable releaseHydrogen) throws InterruptedException {
        synchronized (lock) {
            while (hydrogenCount == 2) {
                lock.wait();
            }
            hydrogenCount++;
            // releaseHydrogen.run() outputs "H". Do not change or remove this line.
            releaseHydrogen.run();
            lock.notifyAll();
        }
    }

    public void oxygen(Runnable releaseOxygen) throws InterruptedException {
        synchronized (lock) {
            while (hydrogenCount < 2) {
                lock.wait();
            }
            // releaseOxygen.run() outputs "O". Do not change or remove this line.
            releaseOxygen.run();
            hydrogenCount = 0;
            lock.notifyAll();
        }
    }
}

public class BuildingH2ODemo {

    public static void main(String[] args) {
        H2O h2o = new H2O();
        String input = "OOHHHH";
        for (char c : input.toCharArray()) {
            if (c == 'H') {
                new Thread(() -> {
                    try {
                        h2o.hydrogen(() -> System.out.print("H"));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            } else if (c == 'O') {
                new Thread(() -> {
                    try {
                        h2o.oxygen(() -> System.out.print("O"));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            }
        }
    }
}