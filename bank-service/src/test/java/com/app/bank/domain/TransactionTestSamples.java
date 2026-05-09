package com.app.bank.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TransactionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Transaction getTransactionSample1() {
        return new Transaction()
            .id(1L)
            .transactionReference("transactionReference1")
            .deviceId("deviceId1")
            .ipAddress("ipAddress1")
            .location("location1")
            .narration("narration1");
    }

    public static Transaction getTransactionSample2() {
        return new Transaction()
            .id(2L)
            .transactionReference("transactionReference2")
            .deviceId("deviceId2")
            .ipAddress("ipAddress2")
            .location("location2")
            .narration("narration2");
    }

    public static Transaction getTransactionRandomSampleGenerator() {
        return new Transaction()
            .id(longCount.incrementAndGet())
            .transactionReference(UUID.randomUUID().toString())
            .deviceId(UUID.randomUUID().toString())
            .ipAddress(UUID.randomUUID().toString())
            .location(UUID.randomUUID().toString())
            .narration(UUID.randomUUID().toString());
    }
}
