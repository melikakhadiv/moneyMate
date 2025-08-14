package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AccountEntityTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static AccountEntity getAccountEntitySample1() {
        return new AccountEntity().id(1L).name("name1");
    }

    public static AccountEntity getAccountEntitySample2() {
        return new AccountEntity().id(2L).name("name2");
    }

    public static AccountEntity getAccountEntityRandomSampleGenerator() {
        return new AccountEntity().id(longCount.incrementAndGet()).name(UUID.randomUUID().toString());
    }
}
