package org.nikhil.examples.concurrency;

class PrintCounter {
    private int counter = 1;
    private int MAX_VALUE;

    public PrintCounter(int MAX_VALUE) {
        this.MAX_VALUE = MAX_VALUE;
    }

    public void print() {
        System.out.printf("%d is printed by %s \n", counter, Thread.currentThread().getName());
        counter++;
    }

    public int getCounter() {
        return counter;
    }

    public void setCounter(int counter) {
        this.counter = counter;
    }

    public int getMAX_VALUE() {
        return MAX_VALUE;
    }

    public void setMAX_VALUE(int MAX_VALUE) {
        this.MAX_VALUE = MAX_VALUE;
    }
}

class OddPrinter implements Runnable {
    private PrintCounter counter;

    public OddPrinter(PrintCounter counter) {
        this.counter = counter;
    }

    @Override
    public void run() {
        while(true) {
            synchronized (counter) {
                if(counter.getCounter() % 2 == 0 && counter.getCounter() <= counter.getMAX_VALUE()) {
                    try {
                        counter.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                if(counter.getCounter() > counter.getMAX_VALUE()) {
                    counter.notifyAll();
                    break;
                }
                counter.print();
                counter.notifyAll();
            }
        }
    }
}

class EvenPrinter implements Runnable {
    private PrintCounter counter;

    public EvenPrinter(PrintCounter counter) {
        this.counter = counter;
    }

    @Override
    public void run() {
        while(true) {
            synchronized (counter) {
                if(counter.getCounter() % 2 != 0 && counter.getCounter() <= counter.getMAX_VALUE()) {
                    try {
                        counter.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                if(counter.getCounter() > counter.getMAX_VALUE()) {
                    counter.notifyAll();
                    break;
                }
                counter.print();
                counter.notifyAll();
            }
        }
    }
}

public class OddEvenPrinterDemo {

    public static void main(String[] args) {
        PrintCounter counter = new PrintCounter(10);

        Thread evenThread = new Thread(new EvenPrinter(counter), "Even Printer");
        Thread oddThread = new Thread(new OddPrinter(counter), "Odd Printer");
        evenThread.start();
        oddThread.start();
    }

}
