package com.tnjug.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * TraditionalThreads.java
 * 
 * Demonstrates traditional threading concepts in Java including:
 * - Basic thread creation and management
 * - Thread pools with ExecutorService
 * - Thread safety issues and solutions
 * - Blocking I/O operations
 * 
 * This serves as the foundation for understanding why virtual threads were introduced.
 */
public class TraditionalThreads {
    
    /**
     * Example 1: Basic Thread Creation
     * Shows how to create and manage individual threads
     */
    public static void basicThreadExample() {
        System.out.println("=== Basic Thread Example ===");
        
//
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        for (int i = 0; i < 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Task " + taskId +
                        " executed by " +
                        Thread.currentThread().getName());
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        executor.shutdown();
        
        System.out.println("Both threads completed\n");
    }
    
    /**
     * Example 2: Thread Pool with ExecutorService
     * Demonstrates efficient thread reuse through thread pools
     */
    public static void threadPoolExample() {
        System.out.println("=== Thread Pool Example ===");
        
        ExecutorService executor = Executors.newFixedThreadPool(4);
        
        for (int i = 0; i < 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Task " + taskId + " executed by " + 
                                 Thread.currentThread().getName());
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Thread pool example completed\n");
    }
    
    /**
     * Example 3: Thread Safety Issues
     * Demonstrates race conditions and how to solve them
     */
    private static int counter = 0;
    private static final AtomicInteger atomicCounter = new AtomicInteger(0);
    
    public static void threadSafetyExample() {
        System.out.println("=== Thread Safety Example ===");
        
        ExecutorService executor = Executors.newFixedThreadPool(10);
        
        // Unsafe counter - will show race conditions
        for (int i = 0; i < 1000; i++) {
            executor.submit(() -> counter++);
        }
        
        // Safe atomic counter
        for (int i = 0; i < 1000; i++) {
            executor.submit(() -> atomicCounter.incrementAndGet());
        }
        
        executor.shutdown();
        try {
            executor.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Unsafe counter: " + counter + " (should be 1000)");
        System.out.println("Safe atomic counter: " + atomicCounter.get());
        System.out.println("Thread safety example completed\n");
    }

    
    /**
     * Example 4: Thread Lifecycle and States
     * Demonstrates different thread states
     */
    public static void threadLifecycleExample() {
        System.out.println("=== Thread Lifecycle Example ===");
        
        Thread thread = new Thread(() -> {
            System.out.println("Thread running: " + Thread.currentThread().getState());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("Thread completing: " + Thread.currentThread().getState());
        });
        
        System.out.println("Thread state (NEW): " + thread.getState());
        
        thread.start();
        System.out.println("Thread state (RUNNABLE): " + thread.getState());
        
        try {
            thread.join();
            System.out.println("Thread state (TERMINATED): " + thread.getState());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Thread lifecycle example completed\n");
    }

    public static void main(String[] args) {
        System.out.println("Traditional Threads Examples");
        System.out.println("============================\n");
        
        basicThreadExample();
//        threadPoolExample();
//        threadSafetyExample();
//        threadLifecycleExample();
//        doTask();
//        doTask();



        System.out.println("All traditional thread examples completed!");
    }

    static void doTask() {

    }


}
