package com.tnjug.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

/**
 * AdvancedVirtualThreads.java
 * 
 * Advanced examples and scenarios with virtual threads:
 * - Structured concurrency patterns
 * - Thread pinning scenarios and solutions
 * - Error handling and recovery
 * - Resource management
 * - Complex coordination patterns
 * - Real-world integration scenarios
 * 
 * This class demonstrates sophisticated usage patterns and edge cases.
 */
public class AdvancedVirtualThreads {
    
    /**
     * Example 1: Structured Concurrency
     * Demonstrates how to coordinate multiple virtual threads with proper error handling
     */
    public static void structuredConcurrency() {
        System.out.println("=== Structured Concurrency ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            // Create multiple concurrent tasks
            CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Result from task 1";
            }, executor);
            
            CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Result from task 2";
            }, executor);
            
            CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Result from task 3";
            }, executor);

            
            // Combine results
            CompletableFuture<String> combined = future1.thenCombine(future2, 
                (result1, result2) -> result1 + " + " + result2)
                .thenCombine(future3, (combined12, result3) -> 
                    combined12 + " + " + result3);
            
            try {
                System.out.println("Combined result: " + combined.get());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println("Structured concurrency example completed\n");
    }
    
    /**
     * Example 2: Virtual Thread Pinning
     * Shows when virtual threads get pinned to carrier threads
     */
    public static void virtualThreadPinning() {
        System.out.println("=== Virtual Thread Pinning ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                System.out.println("Before synchronized block: " + 
                                 Thread.currentThread().getName());
                System.out.println("Is Virtual: " + Thread.currentThread().isVirtual());
                
                synchronized (AdvancedVirtualThreads.class) {
                    System.out.println("Inside synchronized block: " + 
                                     Thread.currentThread().getName());
                    System.out.println("Is Virtual: " + Thread.currentThread().isVirtual());
                    System.out.println("Thread is PINNED to carrier thread!");
                    
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                
                System.out.println("After synchronized block: " + 
                                 Thread.currentThread().getName());
            });
        }
        
        System.out.println("Virtual thread pinning example completed\n");
    }
    

    
    public static void main(String[] args) {
        System.out.println("Advanced Virtual Threads Examples");
        System.out.println("=================================\n");
        
        structuredConcurrency();
        virtualThreadPinning();
        
        System.out.println("All advanced virtual threads examples completed!");
        System.out.println("\nAdvanced Concepts Covered:");
        System.out.println("✓ Structured concurrency patterns");
        System.out.println("✓ Thread pinning and avoidance strategies");
    }
}
