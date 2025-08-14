package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TransactionEntityTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static TransactionEntity getTransactionEntitySample1() {
        return new TransactionEntity().id(1L).description("description1");
    }

    public static TransactionEntity getTransactionEntitySample2() {
        return new TransactionEntity().id(2L).description("description2");
    }

    public static TransactionEntity getTransactionEntityRandomSampleGenerator() {
        return new TransactionEntity().id(longCount.incrementAndGet()).description(UUID.randomUUID().toString());
    }
}
