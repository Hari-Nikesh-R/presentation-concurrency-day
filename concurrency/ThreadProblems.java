package com.tnjug.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ThreadProblems.java
 * 
 * Demonstrates the limitations and problems with traditional threads:
 * - Thread creation overhead
 * - Memory consumption issues
 * - Context switching overhead
 * - Thread pool limitations
 * - Resource contention
 * 
 * These problems led to the development of virtual threads in Project Loom.
 */
public class ThreadProblems {
    
    /**
     * Problem 1: Thread Creation Overhead
     * Creating many threads is expensive and time-consuming
     */
    public static void threadCreationOverhead() {
        System.out.println("=== Thread Creation Overhead ===");
        
        long startTime = System.currentTimeMillis();
        
        // Creating many threads is expensive
        Thread[] threads = new Thread[10000];
        for (int i = 0; i < 10000; i++) {
            threads[i] = new Thread(() -> {
                try {
                    Thread.sleep(100); // Short task
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[i].start();
        }
        
        // Wait for all threads to complete
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("Time to create and run 10,000 threads: " + 
                          (endTime - startTime) + "ms");
        System.out.println("Average time per thread: " + 
                          (endTime - startTime) / 10000.0 + "ms");
        System.out.println("Thread creation overhead example completed\n");
    }
    
    /**
     * Problem 2: Memory Consumption
     * Each thread consumes significant memory (typically 1MB for stack)
     */
    public static void memoryConsumption() {
        System.out.println("=== Memory Consumption ===");
        
        Runtime runtime = Runtime.getRuntime();
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        
        System.out.println("Initial memory usage: " + initialMemory / 1024 / 1024 + " MB");
        
        // Create many threads
        Thread[] threads = new Thread[1000];
        for (int i = 0; i < 1000; i++) {
            threads[i] = new Thread(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[i].start();
        }
        
        long memoryAfterThreads = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = memoryAfterThreads - initialMemory;
        
        System.out.println("Memory used by 1000 threads: " + 
                          memoryUsed / 1024 / 1024 + " MB");
        System.out.println("Average memory per thread: " + 
                          memoryUsed / 1000 / 1024 + " KB");
        
        // Clean up
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        System.out.println("Memory consumption example completed\n");
    }
    
    /**
     * Problem 3: Context Switching Overhead
     * Frequent context switching between threads is expensive
     */
    public static void contextSwitchingOverhead() {
        System.out.println("=== Context Switching Overhead ===");
        
        AtomicInteger contextSwitches = new AtomicInteger(0);
        
        ExecutorService executor = Executors.newFixedThreadPool(100);
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < 1000; i++) {
            executor.submit(() -> {
                // Very short task - causes frequent context switching
                for (int j = 0; j < 100; j++) {
                    Math.random();
                }
                contextSwitches.incrementAndGet();
            });
        }
        
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("Time for 1000 short tasks: " + (endTime - startTime) + "ms");
        System.out.println("Tasks completed: " + contextSwitches.get());
        System.out.println("Context switching overhead example completed\n");
    }
    
    /**
     * Problem 4: Thread Pool Limitations
     * Small thread pools with many blocking tasks cause bottlenecks
     */
    public static void threadPoolLimitations() {
        System.out.println("=== Thread Pool Limitations ===");
        
        // Small thread pool with many blocking tasks
        ExecutorService executor = Executors.newFixedThreadPool(5);
        
        System.out.println("Submitting 20 blocking tasks to a pool of 5 threads...");
        System.out.println("Notice how tasks queue up and wait for available threads.\n");
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < 20; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Task " + taskId + " started on " + 
                                 Thread.currentThread().getName() + 
                                 " at " + System.currentTimeMillis());
                try {
                    Thread.sleep(3000); // Blocking operation
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("Task " + taskId + " completed");
            });
        }
        
        executor.shutdown();
        try {
            executor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("Total time for 20 tasks: " + (endTime - startTime) + "ms");
        System.out.println("Thread pool limitations example completed\n");
    }
    
    /**
     * Problem 5: Thread Starvation
     * Some threads may never get CPU time due to scheduling issues
     */
    public static void threadStarvation() {
        System.out.println("=== Thread Starvation ===");
        
        ExecutorService executor = Executors.newFixedThreadPool(2);
        
        // High priority task that runs for a long time
        executor.submit(() -> {
            System.out.println("High priority task started");
            try {
                Thread.sleep(5000); // Long running task
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("High priority task completed");
        });
        
        // Many low priority tasks that might starve
        for (int i = 0; i < 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Low priority task " + taskId + " started");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("Low priority task " + taskId + " completed");
            });
        }
        
        executor.shutdown();
        try {
            executor.awaitTermination(15, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Thread starvation example completed\n");
    }
    
    /**
     * Problem 6: Deadlock Potential
     * Traditional threads are prone to deadlocks
     */
    public static void deadlockPotential() {
        System.out.println("=== Deadlock Potential ===");
        
        final Object lock1 = new Object();
        final Object lock2 = new Object();
        
        ExecutorService executor = Executors.newFixedThreadPool(2);
        
        // Thread 1: Acquires lock1, then tries lock2
        executor.submit(() -> {
            synchronized (lock1) {
                System.out.println("Thread 1 acquired lock1");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                synchronized (lock2) {
                    System.out.println("Thread 1 acquired lock2");
                }
            }
        });
        
        // Thread 2: Acquires lock2, then tries lock1 (potential deadlock)
        executor.submit(() -> {
            synchronized (lock2) {
                System.out.println("Thread 2 acquired lock2");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                synchronized (lock1) {
                    System.out.println("Thread 2 acquired lock1");
                }
            }
        });
        
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Deadlock potential example completed\n");
    }
    
    public static void main(String[] args) {
        System.out.println("Traditional Thread Problems");
        System.out.println("===========================\n");
        
//        threadCreationOverhead();
//        memoryConsumption();
        contextSwitchingOverhead();
//        threadPoolLimitations();
//        threadStarvation();
//        deadlockPotential();
        
        System.out.println("All thread problems examples completed!");
    }
}
