package com.tnjug.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Main {


    private static void multiply(int number, ExecutorService executorService) {
        for (int i = 1; i <= 10; i++) {
            int finalI = i;
            executorService.submit(() -> {
                System.out.println(number + " x " + finalI + " = " + number * finalI);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException _) {
                }
            });
        }
    }


    public static void main(String[] args) throws InterruptedException {
        long startTime = System.currentTimeMillis();
        ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();

        multiply(2, executorService);
        multiply(4, executorService);
        multiply(6, executorService);

        executorService.shutdown();


        System.out.println("Ended in " + (System.currentTimeMillis() - startTime) / 1000);
    }
}
