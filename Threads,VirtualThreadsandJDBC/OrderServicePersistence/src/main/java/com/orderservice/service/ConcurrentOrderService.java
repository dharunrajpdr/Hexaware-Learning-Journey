
package com.orderservice.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ConcurrentOrderService {

    private final OrderService orderService = new OrderService();

    // =========================================
    // PLATFORM THREADS
    // =========================================

    public void runWithPlatformThreads() throws Exception {

        System.out.println(
                "\n========== PLATFORM THREAD EXECUTION =========="
        );

        ExecutorService executor =
                Executors.newFixedThreadPool(5);

        try {

            List<Callable<String>> tasks = createTasks(20);

            List<Future<String>> results =
                    executor.invokeAll(tasks);

            printResults(results);

        } finally {

            executor.shutdown();

            if (!executor.awaitTermination(
                    60, TimeUnit.SECONDS)) {

                executor.shutdownNow();
            }
        }
    }

    // =========================================
    // VIRTUAL THREADS
    // =========================================

    public void runWithVirtualThreads() throws Exception {

        System.out.println(
                "\n========== VIRTUAL THREAD EXECUTION =========="
        );

        try (ExecutorService executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            List<Callable<String>> tasks = createTasks(20);

            List<Future<String>> results =
                    executor.invokeAll(tasks);

            printResults(results);
        }
    }

    // =========================================
    // CREATE 20 ORDER TASKS
    // =========================================

    private List<Callable<String>> createTasks(int count) {

        List<Callable<String>> tasks = new ArrayList<>();

        for (int i = 1; i <= count; i++) {

            final int taskNumber = i;

            tasks.add(() -> {

                try {

                    // Each invocation obtains its own JDBC connection.
                    return orderService.placeOrder(
                            1,
                            102,
                            1
                    );

                } catch (SQLException e) {

                    throw new RuntimeException(
                            "Order task " + taskNumber + " failed", e
                    );
                }
            });
        }

        return tasks;
    }

    // =========================================
    // DISPLAY RESULTS
    // =========================================

    private void printResults(List<Future<String>> results)
            throws Exception {

        int success = 0;
        int failure = 0;

        for (Future<String> future : results) {

            try {

                String result = future.get();

                if (result.startsWith("SUCCESS")) {
                    success++;
                } else {
                    failure++;
                }

            } catch (ExecutionException e) {

                failure++;

                System.out.println(
                        "Task failed: " + e.getCause().getMessage()
                );
            }
        }

        System.out.println("Total tasks: " + results.size());
        System.out.println("Successful orders: " + success);
        System.out.println("Failed orders: " + failure);
    }
}
