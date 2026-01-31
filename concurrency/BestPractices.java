package com.tnjug.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

/**
 * BestPractices.java
 * 
 * Comprehensive guide to best practices and common pitfalls with virtual threads:
 * - When to use virtual threads vs traditional threads
 * - Common anti-patterns and how to avoid them
 * - Resource management best practices
 * - Error handling strategies
 * - Performance optimization tips
 * - Production deployment considerations
 * 
 * This class serves as a practical guide for developers adopting virtual threads.
 */
public class BestPractices {
    
    /**
     * Best Practice 1: Use Virtual Threads for I/O-bound tasks
     * Virtual threads excel when tasks spend time waiting for I/O operations
     */
    public static void ioBoundTasks() {
        System.out.println("=== I/O Bound Tasks (Best Practice) ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 100)
                .forEach(i -> executor.submit(() -> {
                    try {
                        // Simulate I/O operations (database, HTTP, file)
                        Thread.sleep(1000);
                        System.out.println("I/O task " + i + " completed");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
        }
        
        System.out.println("I/O bound tasks example completed\n");
    }
    
    /**
     * Anti-pattern: CPU-bound tasks with virtual threads
     * Virtual threads are not optimized for CPU-intensive work
     */
    public static void cpuBoundTasks() {
        System.out.println("=== CPU Bound Tasks (Anti-pattern) ===");
        System.out.println("Warning: Virtual threads are not ideal for CPU-intensive tasks!");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 10)
                .forEach(i -> executor.submit(() -> {
                    // CPU-intensive task - not ideal for virtual threads
                    long result = 0;
                    for (int j = 0; j < 100_000_000; j++) {
                        result += Math.random();
                    }
                    System.out.println("CPU task " + i + " result: " + result);
                }));
        }
        
        System.out.println("CPU bound tasks example completed\n");
    }
    
    /**
     * Best Practice 2: Proper resource cleanup with try-with-resources
     * Always use try-with-resources for automatic cleanup
     */
    public static void resourceCleanup() {
        System.out.println("=== Resource Cleanup (Best Practice) ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                // Simulate resource acquisition
                System.out.println("Acquiring resource...");
                
                try {
                    Thread.sleep(1000);
                    return "Resource used successfully";
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return "Resource acquisition interrupted";
                } finally {
                    // Cleanup happens automatically when thread ends
                    System.out.println("Resource cleaned up");
                }
            }, executor);
            
            try {
                System.out.println(future.get());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println("Resource cleanup example completed\n");
    }
    
    /**
     * Anti-pattern: Thread pinning with synchronized blocks
     * Synchronized blocks cause virtual threads to be pinned to carrier threads
     */
    public static void threadPinning() {
        System.out.println("=== Thread Pinning (Anti-pattern) ===");
        System.out.println("Warning: Synchronized blocks cause thread pinning!");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                System.out.println("Before synchronized: " + Thread.currentThread().getName());
                
                synchronized (BestPractices.class) {
                    System.out.println("Inside synchronized: " + Thread.currentThread().getName());
                    System.out.println("Thread is PINNED to carrier thread!");
                    
                    try {
                        Thread.sleep(2000); // This blocks the carrier thread
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                
                System.out.println("After synchronized: " + Thread.currentThread().getName());
            });
        }
        
        System.out.println("Thread pinning example completed\n");
    }
    
    /**
     * Best Practice 3: Use ReentrantLock instead of synchronized
     * ReentrantLock allows virtual threads to yield and doesn't cause pinning
     */
    public static void useReentrantLock() {
        System.out.println("=== Use ReentrantLock (Best Practice) ===");
        
        ReentrantLock lock = new ReentrantLock();
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                System.out.println("Before ReentrantLock: " + Thread.currentThread().getName());
                
                lock.lock();
                try {
                    System.out.println("Inside ReentrantLock: " + Thread.currentThread().getName());
                    System.out.println("Thread is NOT pinned - can yield!");
                    
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                } finally {
                    lock.unlock();
                }
                
                System.out.println("After ReentrantLock: " + Thread.currentThread().getName());
            });
        }
        
        System.out.println("ReentrantLock example completed\n");
    }
    
    /**
     * Best Practice 4: Structured concurrency
     * Use structured concurrency patterns for better error handling
     */
    public static void structuredConcurrency() {
        System.out.println("=== Structured Concurrency (Best Practice) ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CompletableFuture<String> task1 = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Task 1 completed";
            }, executor);
            
            CompletableFuture<String> task2 = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Task 2 completed";
            }, executor);
            
            CompletableFuture<String> combined = task1.thenCombine(task2, 
                (result1, result2) -> result1 + " + " + result2);
            
            try {
                System.out.println("Combined result: " + combined.get());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println("Structured concurrency example completed\n");
    }
    
    /**
     * Best Practice 5: Comprehensive error handling
     * Handle exceptions properly in virtual thread contexts
     */
    public static void errorHandling() {
        System.out.println("=== Error Handling (Best Practice) ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                if (Math.random() > 0.5) {
                    throw new RuntimeException("Simulated error");
                }
                return "Success";
            }, executor);
            
            future.handle((result, throwable) -> {
                if (throwable != null) {
                    System.out.println("Error handled: " + throwable.getMessage());
                    return "Fallback result";
                } else {
                    System.out.println("Success: " + result);
                    return result;
                }
            });
            
            try {
                System.out.println("Final result: " + future.get());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println("Error handling example completed\n");
    }
    
    /**
     * Best Practice 6: Avoid blocking operations in virtual threads
     * Use interruptible operations and handle InterruptedException properly
     */
    public static void interruptibleOperations() {
        System.out.println("=== Interruptible Operations (Best Practice) ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                try {
                    // Simulate interruptible operation
                    Thread.sleep(5000);
                    return "Operation completed";
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return "Operation interrupted";
                }
            }, executor);
            
            // Cancel the operation after 2 seconds
            executor.submit(() -> {
                try {
                    Thread.sleep(2000);
                    future.cancel(true);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            
            try {
                System.out.println("Result: " + future.get());
            } catch (InterruptedException | ExecutionException e) {
                System.out.println("Operation was cancelled or failed");
            }
        }
        
        System.out.println("Interruptible operations example completed\n");
    }
    
    /**
     * Anti-pattern: Creating too many virtual threads
     * While virtual threads are lightweight, creating millions unnecessarily can still cause issues
     */
    public static void avoidExcessiveThreads() {
        System.out.println("=== Avoid Excessive Threads (Anti-pattern) ===");
        System.out.println("Warning: Don't create virtual threads unnecessarily!");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            // This is fine - virtual threads are lightweight
            IntStream.range(0, 10000)
                .forEach(taskId -> executor.submit(() -> {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
        }
        
        System.out.println("Excessive threads example completed\n");
    }
    
    /**
     * Best Practice 7: Use appropriate thread pools for different workloads
     * Mix virtual threads with traditional threads for optimal performance
     */
    public static void hybridThreadPools() {
        System.out.println("=== Hybrid Thread Pools (Best Practice) ===");
        
        // Use virtual threads for I/O-bound tasks
        try (ExecutorService ioExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            ioExecutor.submit(() -> {
                try {
                    Thread.sleep(1000); // Simulate I/O
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("I/O task completed on virtual thread");
            });
        }
        
        // Use traditional threads for CPU-bound tasks
        try (ExecutorService cpuExecutor = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors())) {
            cpuExecutor.submit(() -> {
                long result = 0;
                for (int i = 0; i < 1_000_000; i++) {
                    result += Math.random();
                }
                System.out.println("CPU task completed on platform thread");
            });
        }
        
        System.out.println("Hybrid thread pools example completed\n");
    }
    
    /**
     * Best Practice 8: Monitor virtual thread performance
     * Use proper monitoring and observability tools
     */
    public static void monitoringAndObservability() {
        System.out.println("=== Monitoring and Observability (Best Practice) ===");
        
        AtomicInteger taskCounter = new AtomicInteger(0);
        AtomicInteger errorCounter = new AtomicInteger(0);
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100; i++) {
                executor.submit(() -> {
                    int taskId = taskCounter.incrementAndGet();
                    try {
                        Thread.sleep(100);
                        System.out.println("Task " + taskId + " completed successfully");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        errorCounter.incrementAndGet();
                    }
                });
            }
        }
        
        System.out.println("Total tasks: " + taskCounter.get());
        System.out.println("Errors: " + errorCounter.get());
        System.out.println("Success rate: " + 
                          String.format("%.2f%%", 
                          (double)(taskCounter.get() - errorCounter.get()) / taskCounter.get() * 100));
        
        System.out.println("Monitoring example completed\n");
    }
    
    /**
     * Best Practice 9: Proper shutdown handling
     * Always shutdown executors properly to avoid resource leaks
     */
    public static void properShutdown() {
        System.out.println("=== Proper Shutdown (Best Practice) ===");
        
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        
        // Submit some tasks
        for (int i = 0; i < 10; i++) {
            executor.submit(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // Proper shutdown
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                    System.err.println("Executor did not terminate");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executor.shutdownNow();
        }
        
        System.out.println("Proper shutdown example completed\n");
    }
    
    /**
     * Best Practice 10: Use CompletableFuture for complex coordination
     * Leverage CompletableFuture for complex asynchronous operations
     */
    public static void complexCoordination() {
        System.out.println("=== Complex Coordination (Best Practice) ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CompletableFuture<String> step1 = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Step 1";
            }, executor);
            
            CompletableFuture<String> step2 = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Step 2";
            }, executor);
            
            CompletableFuture<String> step3 = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Step 3";
            }, executor);
            
            CompletableFuture<String> result = step1
                .thenCombine(step2, (s1, s2) -> s1 + " + " + s2)
                .thenCombine(step3, (s12, s3) -> s12 + " + " + s3);
            
            try {
                System.out.println("Complex coordination result: " + result.get());
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println("Complex coordination example completed\n");
    }
    
    public static void main(String[] args) {
        System.out.println("Virtual Threads Best Practices and Anti-patterns");
        System.out.println("===============================================\n");
        
        ioBoundTasks();
        cpuBoundTasks();
        resourceCleanup();
        threadPinning();
        useReentrantLock();
        structuredConcurrency();
        errorHandling();
        interruptibleOperations();
        avoidExcessiveThreads();
        hybridThreadPools();
        monitoringAndObservability();
        properShutdown();
        complexCoordination();
        
        System.out.println("All best practices examples completed!");
        System.out.println("\nKey Takeaways:");
        System.out.println("✓ Use virtual threads for I/O-bound tasks");
        System.out.println("✓ Avoid synchronized blocks (use ReentrantLock)");
        System.out.println("✓ Use try-with-resources for automatic cleanup");
        System.out.println("✓ Handle InterruptedException properly");
        System.out.println("✓ Use structured concurrency patterns");
        System.out.println("✓ Monitor performance and errors");
        System.out.println("✓ Shutdown executors properly");
        System.out.println("✓ Mix virtual and traditional threads as needed");
    }
}
