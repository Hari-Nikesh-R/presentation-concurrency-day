package com.tnjug.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * PerformanceComparison.java
 * 
 * Comprehensive performance comparison between traditional threads and virtual threads:
 * - Thread creation overhead comparison
 * - Memory usage analysis
 * - Throughput measurements for different workloads
 * - I/O bound vs CPU bound performance
 * - Real-world application scenarios
 * 
 * This class provides concrete numbers to demonstrate the benefits of virtual threads.
 */
public class PerformanceComparison {
    
    /**
     * Compare thread creation overhead between traditional and virtual threads
     */
    public static void compareThreadCreation() {
        System.out.println("=== Thread Creation Comparison ===");
        int threadCount = 10000;
        
        // Traditional Threads
        System.out.println("Testing traditional threads...");
        long startTime = System.currentTimeMillis();
        Thread[] traditionalThreads = new Thread[threadCount];
        
        for (int i = 0; i < threadCount; i++) {
            traditionalThreads[i] = new Thread(() -> {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            traditionalThreads[i].start();
        }
        
        for (Thread thread : traditionalThreads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        long traditionalTime = System.currentTimeMillis() - startTime;
        
        // Virtual Threads
        System.out.println("Testing virtual threads...");
        startTime = System.currentTimeMillis();
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, threadCount)
                .forEach(i -> executor.submit(() -> {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
        }
        
        long virtualTime = System.currentTimeMillis() - startTime;
        
        System.out.println("Results:");
        System.out.println("Traditional Threads (" + threadCount + "): " + traditionalTime + "ms");
        System.out.println("Virtual Threads (" + threadCount + "): " + virtualTime + "ms");
        System.out.println("Speedup: " + String.format("%.2f", (double) traditionalTime / virtualTime) + "x");
        System.out.println("Thread creation comparison completed\n");
    }
    
    /**
     * Compare memory usage between traditional and virtual threads
     */
    public static void compareMemoryUsage() throws InterruptedException {
        System.out.println("=== Memory Usage Comparison ===");
        
        Runtime runtime = Runtime.getRuntime();
        int threadCount = 1000;
        
        // Traditional Threads Memory
        System.gc(); // Force garbage collection
        Thread.sleep(1000); // Wait for GC to complete
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[i].start();
        }
        
        long traditionalMemory = runtime.totalMemory() - runtime.freeMemory();
        
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Virtual Threads Memory
        System.gc(); // Force garbage collection
        Thread.sleep(1000); // Wait for GC to complete
        long virtualInitialMemory = runtime.totalMemory() - runtime.freeMemory();
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, threadCount)
                .forEach(i -> executor.submit(() -> {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
        }
        
        long virtualMemory = runtime.totalMemory() - runtime.freeMemory();
        
        System.out.println("Results:");
        System.out.println("Traditional Threads Memory (" + threadCount + " threads): " + 
                          (traditionalMemory - initialMemory) / 1024 / 1024 + " MB");
        System.out.println("Virtual Threads Memory (" + threadCount + " threads): " + 
                          (virtualMemory - virtualInitialMemory) / 1024 / 1024 + " MB");
        
        long traditionalPerThread = (traditionalMemory - initialMemory) / threadCount;
        long virtualPerThread = (virtualMemory - virtualInitialMemory) / threadCount;
        
        System.out.println("Memory per traditional thread: " + traditionalPerThread + " bytes");
        System.out.println("Memory per virtual thread: " + virtualPerThread + " bytes");
        System.out.println("Memory reduction: " + String.format("%.0f", 
                          (double) traditionalPerThread * 1024 / virtualPerThread) + "x");
        System.out.println("Memory usage comparison completed\n");
    }
    
    /**
     * Compare throughput for I/O bound tasks
     */
    public static void compareIOThroughput() {
        System.out.println("=== I/O Throughput Comparison ===");
        
        int taskCount = 1000;
        AtomicInteger completedTasks = new AtomicInteger(0);
        
        // Traditional Thread Pool
        System.out.println("Testing traditional thread pool...");
        long startTime = System.currentTimeMillis();
        ExecutorService traditionalExecutor = Executors.newFixedThreadPool(100);
        
        for (int i = 0; i < taskCount; i++) {
            traditionalExecutor.submit(() -> {
                try {
                    Thread.sleep(100); // Simulate I/O
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                completedTasks.incrementAndGet();
            });
        }
        
        traditionalExecutor.shutdown();
        try {
            traditionalExecutor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long traditionalTime = System.currentTimeMillis() - startTime;
        
        // Virtual Threads
        System.out.println("Testing virtual threads...");
        completedTasks.set(0);
        startTime = System.currentTimeMillis();
        
        try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, taskCount)
                .forEach(i -> virtualExecutor.submit(() -> {
                    try {
                        Thread.sleep(100); // Simulate I/O
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    completedTasks.incrementAndGet();
                }));
        }
        
        long virtualTime = System.currentTimeMillis() - startTime;
        
        System.out.println("Results:");
        System.out.println("Traditional Thread Pool (" + taskCount + " tasks): " + 
                          traditionalTime + "ms");
        System.out.println("Virtual Threads (" + taskCount + " tasks): " + 
                          virtualTime + "ms");
        System.out.println("Tasks per second (Traditional): " + 
                          String.format("%.0f", taskCount * 1000.0 / traditionalTime));
        System.out.println("Tasks per second (Virtual): " + 
                          String.format("%.0f", taskCount * 1000.0 / virtualTime));
        System.out.println("I/O throughput comparison completed\n");
    }
    
    /**
     * Compare CPU bound task performance
     */
    public static void compareCPUBoundTasks() {
        System.out.println("=== CPU Bound Tasks Comparison ===");
        
        int taskCount = 100;
        
        // Traditional Thread Pool
        System.out.println("Testing traditional thread pool for CPU tasks...");
        long startTime = System.currentTimeMillis();
        ExecutorService traditionalExecutor = Executors.newFixedThreadPool(
            Runtime.getRuntime().availableProcessors());
        
        for (int i = 0; i < taskCount; i++) {
            traditionalExecutor.submit(() -> {
                // CPU intensive task
                long result = 0;
                for (int j = 0; j < 10_000_000; j++) {
                    result += Math.random();
                }
            });
        }
        
        traditionalExecutor.shutdown();
        try {
            traditionalExecutor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long traditionalTime = System.currentTimeMillis() - startTime;
        
        // Virtual Threads
        System.out.println("Testing virtual threads for CPU tasks...");
        startTime = System.currentTimeMillis();
        
        try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, taskCount)
                .forEach(i -> virtualExecutor.submit(() -> {
                    // CPU intensive task
                    long result = 0;
                    for (int j = 0; j < 10_000_000; j++) {
                        result += Math.random();
                    }
                }));
        }
        
        long virtualTime = System.currentTimeMillis() - startTime;
        
        System.out.println("Results:");
        System.out.println("Traditional Thread Pool (" + taskCount + " CPU tasks): " + 
                          traditionalTime + "ms");
        System.out.println("Virtual Threads (" + taskCount + " CPU tasks): " + 
                          virtualTime + "ms");
        System.out.println("Performance ratio: " + 
                          String.format("%.2f", (double) traditionalTime / virtualTime) + "x");
        System.out.println("Note: Virtual threads are not optimized for CPU-bound tasks");
        System.out.println("CPU bound tasks comparison completed\n");
    }
    
    /**
     * Compare mixed workload performance
     */
    public static void compareMixedWorkload() {
        System.out.println("=== Mixed Workload Comparison ===");
        
        int ioTaskCount = 500;
        int cpuTaskCount = 50;
        
        // Traditional Thread Pool
        System.out.println("Testing traditional thread pool for mixed workload...");
        long startTime = System.currentTimeMillis();
        ExecutorService traditionalExecutor = Executors.newFixedThreadPool(100);
        
        // I/O tasks
        for (int i = 0; i < ioTaskCount; i++) {
            traditionalExecutor.submit(() -> {
                try {
                    Thread.sleep(200); // Simulate I/O
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // CPU tasks
        for (int i = 0; i < cpuTaskCount; i++) {
            traditionalExecutor.submit(() -> {
                long result = 0;
                for (int j = 0; j < 1_000_000; j++) {
                    result += Math.random();
                }
            });
        }
        
        traditionalExecutor.shutdown();
        try {
            traditionalExecutor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long traditionalTime = System.currentTimeMillis() - startTime;
        
        // Virtual Threads
        System.out.println("Testing virtual threads for mixed workload...");
        startTime = System.currentTimeMillis();
        
        try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            // I/O tasks
            IntStream.range(0, ioTaskCount)
                .forEach(i -> virtualExecutor.submit(() -> {
                    try {
                        Thread.sleep(200); // Simulate I/O
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            
            // CPU tasks
            IntStream.range(0, cpuTaskCount)
                .forEach(i -> virtualExecutor.submit(() -> {
                    long result = 0;
                    for (int j = 0; j < 1_000_000; j++) {
                        result += Math.random();
                    }
                }));
        }
        
        long virtualTime = System.currentTimeMillis() - startTime;
        
        System.out.println("Results:");
        System.out.println("Traditional Thread Pool (mixed workload): " + traditionalTime + "ms");
        System.out.println("Virtual Threads (mixed workload): " + virtualTime + "ms");
        System.out.println("Performance improvement: " + 
                          String.format("%.2f", (double) traditionalTime / virtualTime) + "x");
        System.out.println("Mixed workload comparison completed\n");
    }
    
    /**
     * Compare scalability with increasing load
     */
    public static void compareScalability() {
        System.out.println("=== Scalability Comparison ===");
        
        int[] taskCounts = {100, 1000, 10000, 50000};
        
        System.out.println("Task Count | Traditional (ms) | Virtual (ms) | Speedup");
        System.out.println("-----------|------------------|--------------|--------");
        
        for (int taskCount : taskCounts) {
            // Traditional Thread Pool
            long startTime = System.currentTimeMillis();
            ExecutorService traditionalExecutor = Executors.newFixedThreadPool(100);
            
            for (int i = 0; i < taskCount; i++) {
                traditionalExecutor.submit(() -> {
                    try {
                        Thread.sleep(50); // Simulate I/O
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            
            traditionalExecutor.shutdown();
            try {
                traditionalExecutor.awaitTermination(60, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            long traditionalTime = System.currentTimeMillis() - startTime;
            
            // Virtual Threads
            startTime = System.currentTimeMillis();
            
            try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
                IntStream.range(0, taskCount)
                    .forEach(i -> virtualExecutor.submit(() -> {
                        try {
                            Thread.sleep(50); // Simulate I/O
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }));
            }
            
            long virtualTime = System.currentTimeMillis() - startTime;
            double speedup = (double) traditionalTime / virtualTime;
            
            System.out.printf("%10d | %16d | %12d | %6.2fx%n", 
                            taskCount, traditionalTime, virtualTime, speedup);
        }
        
        System.out.println("Scalability comparison completed\n");
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Performance Comparison: Traditional vs Virtual Threads");
        System.out.println("======================================================\n");
        
//        compareThreadCreation();
//        compareMemoryUsage();
//        compareIOThroughput();
        compareCPUBoundTasks();

        System.out.println("All performance comparisons completed!");

    }
}
