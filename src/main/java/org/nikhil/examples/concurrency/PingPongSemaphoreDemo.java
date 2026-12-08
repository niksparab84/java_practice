package org.nikhil.examples.concurrency;

import java.util.concurrent.Semaphore;

public class PingPongSemaphoreDemo {

    public static void main(String[] args) {
        Semaphore pingSemaphore = new Semaphore(1); // Start with ping allowed
        Semaphore pongSemaphore = new Semaphore(0); // Start with pong blocked
        int MAX_LIMIT = 10; // Limit the number of ping-pong exchanges

        Thread pingThread = new Thread(() -> {
            for(int i = 0; i < MAX_LIMIT; i++) {
                try {
                    pingSemaphore.acquire();
                    System.out.println("Ping + "+Thread.currentThread().getName());
                    pongSemaphore.release();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        Thread pongThread = new Thread(() -> {
            for(int i = 0; i < MAX_LIMIT; i++) {
                try {
                    pongSemaphore.acquire();
                    System.out.println("Pong + "+Thread.currentThread().getName());
                    pingSemaphore.release();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        pingThread.start();
        pongThread.start();
    }
}
