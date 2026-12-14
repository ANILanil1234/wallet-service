package com.wallet;

import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.List;

public class ConcurrentTransferTest {

    public static void main(String[] args) {

        PaymentService service = new PaymentService();

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        List<Future<?>> futures = new ArrayList<>();

        BigDecimal amount = new BigDecimal("100");

        for (int i = 0; i < 100; i++) {

            futures.add(executor.submit(() ->
                service.transferMoney(1, 2, amount)
            ));
        }

        executor.shutdown();

        int success = 0;
        int insufficientFunds = 0;
        int unexpectedFailures = 0;

        for (Future<?> future : futures) {
            try {
                future.get();
                success++;

            } catch (ExecutionException e) {

                if (e.getCause()
                        instanceof InsufficientFundsException) {
                    insufficientFunds++;
                } else {
                    unexpectedFailures++;
                    System.out.println(e.getCause());
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                executor.shutdownNow();
                throw new RuntimeException(e);
            }
        }

        System.out.println("Successful operations: " + success);

        System.out.println("Insufficient funds: "
                + insufficientFunds);

        System.out.println("Unexpected failures: "
                + unexpectedFailures);

        com.mysql.cj.jdbc.AbandonedConnectionCleanupThread
                .checkedShutdown();
    }
}