package com.app.bank.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class BankAccountTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static BankAccount getBankAccountSample1() {
        return new BankAccount()
            .id(1L)
            .accountNumber("accountNumber1")
            .currency("currency1")
            .ipAddress("ipAddress1")
            .location("location1")
            .deviceId("deviceId1");
    }

    public static BankAccount getBankAccountSample2() {
        return new BankAccount()
            .id(2L)
            .accountNumber("accountNumber2")
            .currency("currency2")
            .ipAddress("ipAddress2")
            .location("location2")
            .deviceId("deviceId2");
    }

    public static BankAccount getBankAccountRandomSampleGenerator() {
        return new BankAccount()
            .id(longCount.incrementAndGet())
            .accountNumber(UUID.randomUUID().toString())
            .currency(UUID.randomUUID().toString())
            .ipAddress(UUID.randomUUID().toString())
            .location(UUID.randomUUID().toString())
            .deviceId(UUID.randomUUID().toString());
    }
}
