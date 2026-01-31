package com.tnjug.concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * WebServerExample.java
 * 
 * Real-world application example demonstrating virtual threads in a web server context:
 * - Simulated web server handling HTTP requests
 * - Database operations simulation
 * - External API calls simulation
 * - Performance comparison between traditional and virtual threads
 * - Load testing scenarios
 * - Resource management in production-like environment
 * 
 * This example shows how virtual threads excel in I/O-bound web applications.
 */
public class WebServerExample {
    
    /**
     * Simulated web server that can use either traditional or virtual threads
     */
    public static class WebServer {
        private final ExecutorService executor;
        private final AtomicInteger requestCounter = new AtomicInteger(0);
        private final AtomicInteger activeRequests = new AtomicInteger(0);
        private final boolean useVirtualThreads;
        
        public WebServer(boolean useVirtualThreads) {
            this.useVirtualThreads = useVirtualThreads;
            if (useVirtualThreads) {
                this.executor = Executors.newVirtualThreadPerTaskExecutor();
                System.out.println("WebServer initialized with Virtual Threads");
            } else {
                this.executor = Executors.newFixedThreadPool(100);
                System.out.println("WebServer initialized with Traditional Thread Pool (100 threads)");
            }
        }
        
        /**
         * Handle different types of HTTP requests
         */
        public CompletableFuture<String> handleRequest(String request) {
            int requestId = requestCounter.incrementAndGet();
            activeRequests.incrementAndGet();
            
            return CompletableFuture.supplyAsync(() -> {
                try {
                    System.out.println("[" + getCurrentTime() + "] Processing request " + requestId + 
                                     " (" + request + ") on " + Thread.currentThread().getName() + 
                                     " [Active: " + activeRequests.get() + "]");
                    
                    String response = processRequest(request, requestId);
                    
                    System.out.println("[" + getCurrentTime() + "] Completed request " + requestId + 
                                     " [Active: " + activeRequests.decrementAndGet() + "]");
                    
                    return response;
                } catch (Exception e) {
                    activeRequests.decrementAndGet();
                    return "Error processing request " + requestId + ": " + e.getMessage();
                }
            }, executor);
        }
        
        /**
         * Simulate different types of request processing
         */
        private String processRequest(String request, int requestId) throws InterruptedException {
            if (request.contains("database")) {
                return simulateDatabaseOperation(requestId);
            } else if (request.contains("api")) {
                return simulateExternalAPICall(requestId);
            } else if (request.contains("file")) {
                return simulateFileOperation(requestId);
            } else {
                return simulateQuickProcessing(requestId);
            }
        }
        
        /**
         * Simulate database operation (I/O bound)
         */
        private String simulateDatabaseOperation(int requestId) throws InterruptedException {
            Thread.sleep(2000); // Simulate database query
            return "Database result for request " + requestId;
        }
        
        /**
         * Simulate external API call (I/O bound)
         */
        private String simulateExternalAPICall(int requestId) throws InterruptedException {
            Thread.sleep(1500); // Simulate HTTP call to external service
            return "API response for request " + requestId;
        }
        
        /**
         * Simulate file operation (I/O bound)
         */
        private String simulateFileOperation(int requestId) throws InterruptedException {
            Thread.sleep(1000); // Simulate file read/write
            return "File operation result for request " + requestId;
        }
        
        /**
         * Simulate quick processing (CPU bound)
         */
        private String simulateQuickProcessing(int requestId) throws InterruptedException {
            Thread.sleep(500); // Simulate quick processing
            return "Quick processing result for request " + requestId;
        }
        
        /**
         * Get current timestamp
         */
        private String getCurrentTime() {
            return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        }
        
        /**
         * Shutdown the server
         */
        public void shutdown() {
            executor.shutdown();
            try {
                executor.awaitTermination(30, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        /**
         * Get server statistics
         */
        public ServerStats getStats() {
            return new ServerStats(
                requestCounter.get(),
                activeRequests.get(),
                useVirtualThreads
            );
        }
    }
    
    /**
     * Server statistics
     */
    public static class ServerStats {
        public final int totalRequests;
        public final int activeRequests;
        public final boolean useVirtualThreads;
        
        public ServerStats(int totalRequests, int activeRequests, boolean useVirtualThreads) {
            this.totalRequests = totalRequests;
            this.activeRequests = activeRequests;
            this.useVirtualThreads = useVirtualThreads;
        }
        
        @Override
        public String toString() {
            return String.format("ServerStats{total=%d, active=%d, virtual=%s}", 
                               totalRequests, activeRequests, useVirtualThreads);
        }
    }
    
    /**
     * Compare web server performance between traditional and virtual threads
     */
    public static void compareWebServerPerformance() {
        System.out.println("=== Web Server Performance Comparison ===");
        
        int requestCount = 1000;
        
        // Test with traditional thread pool
        System.out.println("\n--- Traditional Thread Pool ---");
        WebServer traditionalServer = new WebServer(false);
        
        long startTime = System.currentTimeMillis();
        
        CompletableFuture<String>[] traditionalFutures = IntStream.range(0, requestCount)
            .mapToObj(i -> traditionalServer.handleRequest("api-call-" + i))
            .toArray(CompletableFuture[]::new);
        
        CompletableFuture<Void> allTraditional = CompletableFuture.allOf(traditionalFutures);
        
        try {
            allTraditional.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        
        long traditionalTime = System.currentTimeMillis() - startTime;
        ServerStats traditionalStats = traditionalServer.getStats();
        traditionalServer.shutdown();
        
        // Test with virtual threads
        System.out.println("\n--- Virtual Threads ---");
        WebServer virtualServer = new WebServer(true);
        
        startTime = System.currentTimeMillis();
        
        CompletableFuture<String>[] virtualFutures = IntStream.range(0, requestCount)
            .mapToObj(i -> virtualServer.handleRequest("api-call-" + i))
            .toArray(CompletableFuture[]::new);
        
        CompletableFuture<Void> allVirtual = CompletableFuture.allOf(virtualFutures);
        
        try {
            allVirtual.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        
        long virtualTime = System.currentTimeMillis() - startTime;
        ServerStats virtualStats = virtualServer.getStats();
        virtualServer.shutdown();
        
        // Results
        System.out.println("\n--- Results ---");
        System.out.println("Traditional Thread Pool: " + traditionalTime + "ms");
        System.out.println("Virtual Threads: " + virtualTime + "ms");
        System.out.println("Performance improvement: " + 
                          String.format("%.2f", (double) traditionalTime / virtualTime) + "x");
        System.out.println("Requests per second (Traditional): " + 
                          String.format("%.0f", requestCount * 1000.0 / traditionalTime));
        System.out.println("Requests per second (Virtual): " + 
                          String.format("%.0f", requestCount * 1000.0 / virtualTime));
        System.out.println("Traditional Stats: " + traditionalStats);
        System.out.println("Virtual Stats: " + virtualStats);
    }
    
    /**
     * Demonstrate mixed workload handling
     */
    public static void demonstrateMixedWorkload() {
        System.out.println("\n=== Mixed Workload Demonstration ===");
        
        WebServer server = new WebServer(true);
        
        // Simulate mixed workload
        CompletableFuture<String> dbRequest = server.handleRequest("database-query");
        CompletableFuture<String> apiRequest = server.handleRequest("api-call");
        CompletableFuture<String> fileRequest = server.handleRequest("file-operation");
        CompletableFuture<String> quickRequest = server.handleRequest("quick-processing");
        
        try {
            System.out.println("Quick response: " + quickRequest.get());
            System.out.println("File response: " + fileRequest.get());
            System.out.println("API response: " + apiRequest.get());
            System.out.println("Database response: " + dbRequest.get());
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        
        server.shutdown();
    }
    
    /**
     * Load testing simulation
     */
    public static void loadTesting() {
        System.out.println("\n=== Load Testing ===");
        
        int[] loadLevels = {100, 500, 1000, 2000, 5000};
        
        System.out.println("Load Level | Traditional (ms) | Virtual (ms) | Speedup");
        System.out.println("-----------|-------------------|--------------|--------");
        
        for (int load : loadLevels) {
            // Traditional
            WebServer traditionalServer = new WebServer(false);
            long startTime = System.currentTimeMillis();
            
            try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
                IntStream.range(0, load)
                    .mapToObj(i -> traditionalServer.handleRequest("api-call-" + i))
                    .toArray(CompletableFuture[]::new);
            }
            
            long traditionalTime = System.currentTimeMillis() - startTime;
            traditionalServer.shutdown();
            
            // Virtual
            WebServer virtualServer = new WebServer(true);
            startTime = System.currentTimeMillis();
            
            try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
                IntStream.range(0, load)
                    .mapToObj(i -> virtualServer.handleRequest("api-call-" + i))
                    .toArray(CompletableFuture[]::new);
            }
            
            long virtualTime = System.currentTimeMillis() - startTime;
            virtualServer.shutdown();
            
            double speedup = (double) traditionalTime / virtualTime;
            System.out.printf("%10d | %17d | %12d | %6.2fx%n", 
                            load, traditionalTime, virtualTime, speedup);
        }
    }
    
    /**
     * Demonstrate error handling in web server context
     */
    public static void errorHandlingDemo() {
        System.out.println("\n=== Error Handling Demo ===");
        
        WebServer server = new WebServer(true);
        
        // Simulate various scenarios
        CompletableFuture<String> successRequest = server.handleRequest("quick-processing");
        CompletableFuture<String> timeoutRequest = server.handleRequest("database-query");
        CompletableFuture<String> errorRequest = CompletableFuture.supplyAsync(() -> {
            throw new RuntimeException("Simulated server error");
        }, server.executor);
        
        try {
            System.out.println("Success: " + successRequest.get());
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Success request failed: " + e.getMessage());
        }
        
        try {
            String result = timeoutRequest.get(1, TimeUnit.SECONDS);
            System.out.println("Timeout request: " + result);
        } catch (TimeoutException e) {
            System.out.println("Request timed out");
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Timeout request failed: " + e.getMessage());
        }
        
        try {
            String result = errorRequest.get();
            System.out.println("Error request: " + result);
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Error request failed: " + e.getCause().getMessage());
        }
        
        server.shutdown();
    }
    
    /**
     * Demonstrate resource management in web server
     */
    public static void resourceManagementDemo() {
        System.out.println("\n=== Resource Management Demo ===");
        
        AtomicInteger connectionCount = new AtomicInteger(0);
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            // Simulate connection handling
            for (int i = 0; i < 100; i++) {
                final int connectionId = i;
                executor.submit(() -> {
                    int currentConnections = connectionCount.incrementAndGet();
                    System.out.println("Connection " + connectionId + " established " +
                                     "(Total: " + currentConnections + ")");
                    
                    try {
                        // Simulate connection usage
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        int remainingConnections = connectionCount.decrementAndGet();
                        System.out.println("Connection " + connectionId + " closed " +
                                         "(Remaining: " + remainingConnections + ")");
                    }
                });
            }
        }
        
        System.out.println("Resource management demo completed");
    }
    
    public static void main(String[] args) {
        System.out.println("Web Server Example with Virtual Threads");
        System.out.println("=======================================\n");
        
        compareWebServerPerformance();
//        demonstrateMixedWorkload();
//        loadTesting();
//        errorHandlingDemo();
//        resourceManagementDemo();
        
        System.out.println("\nAll web server examples completed!");
    }
}
