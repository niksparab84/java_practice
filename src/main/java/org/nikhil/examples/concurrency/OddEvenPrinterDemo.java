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

// make a single class that implements Runnable and takes a PrintCounter object and prints the counter value until it reaches MAX_VALUE.
class CountPrinter implements Runnable {
    private PrintCounter counter;
    private int threadId;

    public CountPrinter(PrintCounter counter, int threadId) {
        this.counter = counter;
        this.threadId = threadId;
    }

    @Override
    public void run() {
        while(true) {
            synchronized (counter) {
                if(counter.getCounter() > counter.getMAX_VALUE()) {
                    counter.notifyAll();
                    break;
                }
                if(counter.getCounter() % 2 != threadId) {
                    try {
                        counter.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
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

        //Thread evenThread = new Thread(new EvenPrinter(counter), "Even Printer");
        //Thread oddThread = new Thread(new OddPrinter(counter), "Odd Printer");
        //evenThread.start();
        //oddThread.start();

        Thread oddThread = new Thread(new CountPrinter(counter, 1), "Odd Printer");
        Thread evenThread = new Thread(new CountPrinter(counter, 0), "Even Printer");
        oddThread.start();
        evenThread.start();

        oddThread.start(); // it will throw IllegalThreadStateException because thread is already started
    }
}

// why wait() method should be called in while loop and not in if condition?
// The wait() method should be called in a while loop instead of an if condition to handle spurious wakeups and ensure
// that the condition is re-evaluated after being notified.
// If wait() is called in an if condition, the thread may proceed without checking the condition again after being notified,
// which can lead to incorrect behavior. Using a while loop ensures that the thread will only proceed when the condition is actually met,
// providing a more robust and reliable synchronization mechanism.
// This is why in the OddPrinter and EvenPrinter classes, the wait() method is called inside a while loop that checks the condition before proceeding.

// What is spurious wakeup?
// A spurious wakeup is an event where a thread that is waiting on a condition variable (using wait()) is awakened without being notified (using notify() or notifyAll())
// and without the condition it was waiting for being true. This can happen due to various reasons, such as system interrupts or other internal mechanisms of the JVM.
// Spurious wakeups are rare but can occur and they can lead to unexpected behavior if the waiting thread does not recheck the condition it was waiting for.
// To handle spurious wakeups, it is recommended to always call wait() inside a while loop that checks the condition being waited for. This way, even if a spurious wakeup occurs,
// the thread will re-evaluate the condition and only proceed when the condition is actually met.
// In the OddPrinter and EvenPrinter classes, the wait() method is called inside a while loop that checks the condition (whether the counter is odd or even) before proceeding.
// This ensures that even if a spurious wakeup occurs, the thread will recheck the condition and only proceed when it is actually its turn to print.
// wait() method should always be called in a while loop to guard against spurious wakeups and ensure that the condition is re-evaluated after being notified.
// This is a best practice in concurrent programming to avoid unexpected behavior and ensure correct synchronization between threads.

// What is the difference between notify() and notifyAll()?
// The notify() method wakes up a single thread that is waiting on the object's monitor (the object that the thread is synchronized on).
// If multiple threads are waiting, it will wake up one of them.
// The notifyAll() method wakes up all threads that are waiting on the object's monitor/lock. If multiple threads are waiting,
// they will all be awakened and will compete for the lock when it becomes available.
// This can be useful when you want to ensure that all waiting threads have a chance to proceed.

// one more question, why we are using notifyAll() instead of notify() in the above code?
// In the above code, notifyAll() is used instead of notify() to ensure that all waiting threads are awakened when the counter is incremented. This is important because
// there are two threads (the odd and even printers) that are waiting for their turn to print. If notify() were used instead, only one of the waiting threads would
// be awakened, which could lead to a situation where the other thread remains blocked indefinitely, causing a deadlock.
// By using notifyAll(), both threads are awakened and can compete for the lock, ensuring that the printing continues smoothly without any thread being left
// waiting unnecessarily.

// what will happen here if we call oddThread.start() again? will it throw an exception or will it run again?
// If we call oddThread.start() again, it will throw an IllegalThreadStateException
// because a thread can only be started once. Once a thread has been started, it cannot be restarted or run again. If we want to run the same code again,
// we need to create a new thread object and start it.
// In this case, we can create a new thread object and start it again if we want to run the same code again.
// For example, we can create a new thread object and start it again like this:
// Thread oddThread2 = new Thread(new CountPrinter(counter, 1), "Odd Printer 2");
// oddThread2.start();

// Why is it so ?
// In Java, a thread can only be started once because the start() method is designed to transition the thread from the "new" state to the "runnable" state.
// Once a thread has been started, it cannot be restarted or run again because it has already completed its lifecycle. If we want to run the same code again,
// we need to create a new thread object and start it. This is because each thread object represents a single execution of a task and once that task has been completed,
// the thread object cannot be reused.
// In summary, a thread can only be started once because it represents a single execution of a task, and once that task has been completed, the thread object cannot be reused.
// If we want to run the same code again, we need to create a new thread object and start it.
// In this case, we can create a new thread object and start it again like this:
// Thread oddThread2 = new Thread(new CountPrinter(counter, 1), "Odd Printer 2");
// oddThread2.start();

// Can waiting thread wake up without notify() or notifyAll() being called? If yes, then how?
// Yes, a waiting thread can wake up without notify() or notifyAll() being called.
// This can happen due to a phenomenon called "spurious wakeup". A spurious wakeup is an event where a thread that is waiting on a condition variable (using wait())
// is awakened without being notified (using notify() or notifyAll()) and without the condition it was waiting for being true. This can happen due to various reasons,
// such as system interrupts or other internal mechanisms of the JVM. Spurious wakeups are rare but can occur and they can lead to unexpected behavior if the waiting
// thread does not recheck the condition it was waiting for. To handle spurious wakeups, it is recommended to always call wait() inside a while loop that checks the
// condition being waited for.
// OS-level synchronization and Optimizations in the JVM can also cause a waiting thread to wake up without notify() or notifyAll() being called.
// For example, the JVM may decide to wake up a waiting thread to optimize resource usage or to prevent deadlocks. In such cases, the waiting thread
// may be awakened even if notify() or notifyAll() has not been called. However, this is a rare occurrence and should not be relied upon in normal programming practice.
// It is always recommended to use notify() or notifyAll() to wake up waiting threads in a controlled manner.
