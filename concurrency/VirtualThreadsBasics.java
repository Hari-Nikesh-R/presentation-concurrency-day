package com.tnjug.concurrency;

import java.util.concurrent.*;
import java.util.stream.IntStream;

/**
 * VirtualThreadsBasics.java
 * 
 * Demonstrates virtual threads introduced in Java 21 (Project Loom):
 * - Creating virtual threads
 * - Massive concurrency capabilities
 * - Blocking I/O with virtual threads
 * - Virtual thread properties and characteristics
 * - Comparison with traditional threads
 * 
 * Virtual threads are lightweight threads managed by the JVM,
 * allowing millions of concurrent operations with minimal overhead.
 */
public class VirtualThreadsBasics {
    
    /**
     * Example 1: Creating Virtual Threads
     * Shows different ways to create and manage virtual threads
     */
    public static void createVirtualThreads() {
        System.out.println("=== Creating Virtual Threads ===");
        
        // Method 1: Using Thread.ofVirtual()
        Thread virtualThread1 = Thread.ofVirtual()
            .name("virtual-thread-1")
            .start(() -> {
                System.out.println("Virtual Thread 1: " + Thread.currentThread().getName());
                System.out.println("Is Virtual: " + Thread.currentThread().isVirtual());
                System.out.println("Thread Group: " + Thread.currentThread().getThreadGroup().getName());
            });
        
        // Method 2: Using Executors.newVirtualThreadPerTaskExecutor()
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                System.out.println("Virtual Thread 2: " + Thread.currentThread().getName());
                System.out.println("Is Virtual: " + Thread.currentThread().isVirtual());
                System.out.println("Thread Group: " + Thread.currentThread().getThreadGroup().getName());
            });
        }
        
        // Method 3: Creating virtual thread without starting
        Thread virtualThread3 = Thread.ofVirtual()
            .name("virtual-thread-3")
            .unstarted(() -> {
                System.out.println("Virtual Thread 3: " + Thread.currentThread().getName());
                System.out.println("Is Virtual: " + Thread.currentThread().isVirtual());
            });
        
        virtualThread3.start();
        
        try {
            virtualThread1.join();
            virtualThread3.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Virtual thread creation example completed\n");
    }
    
    /**
     * Example 2: Massive Concurrency with Virtual Threads
     * Demonstrates the ability to create millions of virtual threads
     */
    public static void massiveConcurrency() {
        System.out.println("=== Massive Concurrency ===");
        
        long startTime = System.currentTimeMillis();
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            // Create 100,000 virtual threads - impossible with traditional threads
            IntStream.range(0, 100_000)
                .forEach(i -> executor.submit(() -> {
                    try {
                        Thread.sleep(100); // Simulate work
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("Time to create and run 100,000 virtual threads: " + 
                          (endTime - startTime) + "ms");
        System.out.println("Average time per virtual thread: " + 
                          (endTime - startTime) / 100000.0 + "ms");
        System.out.println("Massive concurrency example completed\n");
    }
    
    /**
     * Example 3: Blocking I/O with Virtual Threads
     * Shows how virtual threads excel at I/O-bound operations
     */
    public static void blockingIOWithVirtualThreads() {
        System.out.println("=== Blocking I/O with Virtual Threads ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 1000; i++) {
                final int requestId = i;
                executor.submit(() -> {
                    System.out.println("Processing request " + requestId + 
                                     " on " + Thread.currentThread().getName());
                    
                    // Simulate blocking I/O (database call, HTTP request, file read)
                    try {
                        Thread.sleep(1000); // Simulates database call
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    
                    System.out.println("Completed request " + requestId);
                });
            }
        }
        
        System.out.println("Blocking I/O with virtual threads example completed\n");
    }

    
    /**
     * Example 4: Virtual Thread Lifecycle
     * Shows the lifecycle of virtual threads
     */
    public static void virtualThreadLifecycle() {
        System.out.println("=== Virtual Thread Lifecycle ===");
        
        Thread virtualThread = Thread.ofVirtual()
            .name("lifecycle-demo")
            .start(() -> {
                Thread current = Thread.currentThread();
                System.out.println("Thread State (RUNNING): " + current.getState());
                System.out.println("Thread Name: " + current.getName());
                
                try {
                    Thread.sleep(1000);
                    System.out.println("After sleep - State: " + current.getState());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Thread interrupted");
                }
                
                System.out.println("Thread completing");
            });
        
        System.out.println("Thread State (from main): " + virtualThread.getState());
        
        try {
            virtualThread.join();
            System.out.println("Thread State after join: " + virtualThread.getState());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Virtual thread lifecycle example completed\n");
    }
    
    /**
     * Example 5: Virtual Thread vs Platform Thread Comparison
     * Direct comparison between virtual and platform threads
     */
    public static void virtualVsPlatformThreads() {
        System.out.println("=== Virtual vs Platform Threads ===");
        
        // Platform Thread
        Thread platformThread = new Thread(() -> {
            System.out.println("Platform Thread: " + Thread.currentThread().getName());
            System.out.println("Is Virtual: " + Thread.currentThread().isVirtual());
            System.out.println("Thread Group: " + Thread.currentThread().getThreadGroup().getName());
        });
        
        // Virtual Thread
        Thread virtualThread = Thread.ofVirtual()
            .name("comparison-virtual-thread")
            .start(() -> {
                System.out.println("Virtual Thread: " + Thread.currentThread().getName());
                System.out.println("Is Virtual: " + Thread.currentThread().isVirtual());
                System.out.println("Thread Group: " + Thread.currentThread().getThreadGroup().getName());
            });
        
        platformThread.start();
        
        try {
            platformThread.join();
            virtualThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Virtual vs Platform threads comparison completed\n");
    }
    

    
    public static void main(String[] args) {
        System.out.println("Virtual Threads Basics");
        System.out.println("======================\n");
        
//        createVirtualThreads();
//        massiveConcurrency();
        blockingIOWithVirtualThreads();
//        virtualThreadLifecycle();
//        virtualVsPlatformThreads();

        System.out.println("All virtual threads basics examples completed!");
    }
}
