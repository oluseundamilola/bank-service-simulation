package com.app.bank.extended.service;

import com.app.bank.domain.enumeration.TransactionStatus;
import com.app.bank.domain.enumeration.TransactionType;
import com.app.bank.extended.DTOs.TransactionEventDTO;
import com.app.bank.extended.DTOs.enums.FraudScenario;
import com.app.bank.extended.events.TransactionEventPublisher;
import com.app.bank.extended.utils.BankAccountUtils;
import com.app.bank.service.TransactionService;
import com.app.bank.service.dto.BankAccountDTO;
import com.app.bank.service.dto.TransactionDTO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionSimulationService {

    private final BankAccountUtils bankAccountUtils;
    private final TransactionService transactionService;

    private final Random random = new Random();
    private final TransactionEventPublisher transactionEventPublisher;

    /**
     * Automatically starts when the application starts.
     */
    @PostConstruct
    public void startTransactionGenerator() {

        Thread simulatorThread = new Thread(this::runSimulation);

        simulatorThread.setDaemon(true);
        simulatorThread.setName("transaction-simulator-thread");

        simulatorThread.start();

        log.info("[SIMULATOR] Transaction simulator started successfully");
    }

    /**
     * Infinite transaction simulation loop.
     */
    private void runSimulation() {

        try {

            // Allow Spring + DB + Liquibase finish startup
            Thread.sleep(10000);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }

        while (true) {

            try {

                List<BankAccountDTO> activeAccounts =
                    bankAccountUtils.getActiveAccounts();

                if (activeAccounts.size() < 2) {

                    log.warn("[SIMULATOR] Not enough active accounts to simulate transfers");

                    Thread.sleep(30000);

                    continue;
                }

                BankAccountDTO sender =
                    pickRandomSender(activeAccounts);

                BankAccountDTO receiver =
                    pickRandomReceiver(activeAccounts, sender);

                BigDecimal amount =
                    generateTransferAmount(sender);

                TransactionDTO transaction =
                    buildPendingTransaction(sender, receiver, amount);

                FraudScenario scenario = randomScenario();

                applyFraudScenario(transaction, scenario);



                TransactionDTO savedTransaction =
                    transactionService.save(transaction);

                TransactionEventDTO eventToPublish = convertTransactionToEvent(savedTransaction);
                eventToPublish.setCustomerBalance(sender.getBalance());
                transactionEventPublisher.publishTransaction(eventToPublish);




                log.info(
                    "[SIMULATOR] Transaction Generated | Ref: {} | From: {} | To: {} | Amount: {}",
                    savedTransaction.getTransactionReference(),
                    sender.getAccountNumber(),
                    receiver.getAccountNumber(),
                    amount
                );

                sleepRandomly();

            } catch (Exception e) {

                log.error("[SIMULATOR] Error while generating transaction", e);

                try {

                    Thread.sleep(5000);

                } catch (InterruptedException interruptedException) {

                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * Pick random sender.
     */
    private BankAccountDTO pickRandomSender(
        List<BankAccountDTO> accounts
    ) {

        BankAccountDTO sender =
            accounts.get(random.nextInt(accounts.size()));

        // Ensure sender has money
        while (
            sender.getBalance() == null ||
                sender.getBalance().compareTo(BigDecimal.valueOf(100)) <= 0
        ) {

            sender =
                accounts.get(random.nextInt(accounts.size()));
        }

        return sender;
    }

    /**
     * Pick random receiver.
     */
    private BankAccountDTO pickRandomReceiver(
        List<BankAccountDTO> accounts,
        BankAccountDTO sender
    ) {

        BankAccountDTO receiver =
            accounts.get(random.nextInt(accounts.size()));

        while (
            receiver.getAccountNumber()
                .equals(sender.getAccountNumber())
        ) {

            receiver =
                accounts.get(random.nextInt(accounts.size()));
        }

        return receiver;
    }

    /**
     * Generate realistic transfer amount.
     */
    private BigDecimal generateTransferAmount(
        BankAccountDTO sender
    ) {

        BigDecimal senderBalance = sender.getBalance();

        int percentage = random.nextInt(15) + 1;

        BigDecimal amount =
            senderBalance.multiply(
                BigDecimal.valueOf(percentage)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            );

        // Minimum transaction amount
        if (amount.compareTo(BigDecimal.valueOf(100)) < 0) {

            amount = BigDecimal.valueOf(100);
        }

        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private FraudScenario randomScenario() {

        int chance = random.nextInt(100);

        if (chance < 65) {
            return FraudScenario.NORMAL;
        }

        if (chance < 78) {
            return FraudScenario.RAPID_VELOCITY;
        }

        if (chance < 88) {
            return FraudScenario.HIGH_AMOUNT;
        }

        if (chance < 95) {
            return FraudScenario.IMPOSSIBLE_LOCATION;
        }

        if (chance < 99) {
            return FraudScenario.CRYPTO_SCAM;
        }

        return FraudScenario.ACCOUNT_TAKEOVER;
    }

    /**
     * Build transaction object.
     */
    private TransactionDTO buildPendingTransaction(
        BankAccountDTO sender,
        BankAccountDTO receiver,
        BigDecimal amount
    ) {

        TransactionDTO transaction = new TransactionDTO();
        transaction.setIsBlocked(false);

        transaction.setTransactionReference(
            generateTransactionReference()
        );

        transaction.setAmount(amount);

        transaction.setTransactionType(
            TransactionType.TRANSFER
        );

        transaction.setStatus(
            TransactionStatus.PENDING
        );

        transaction.setFromAccount(sender);

        transaction.setToAccount(receiver);

        transaction.setDeviceId(
            sender.getDeviceId()
        );

        transaction.setIpAddress(
            sender.getIpAddress()
        );

        transaction.setLocation(
            sender.getLocation()
        );

        transaction.setNarration(
            generateNarration()
        );

        transaction.setCreatedAt(
            Instant.now()
        );

        return transaction;
    }

    /**
     * Generate transaction reference.
     */
    private String generateTransactionReference() {

        return "TX-" +
            UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }

    /**
     * Generate random device ID.
     */
    private String generateDeviceId() {

        return "HUAWEI-" +
            UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    /**
     * Generate random IP address.
     */
    private String generateIpAddress() {

        return
            random.nextInt(255) + "." +
                random.nextInt(255) + "." +
                random.nextInt(255) + "." +
                random.nextInt(255);
    }

    /**
     * Generate random location.
     */
    private String generateLocation() {

        List<String> locations = List.of(
            "Lagos",
            "Abuja",
            "Port Harcourt",
            "Kano",
            "Ibadan",
            "Enugu"
        );

        return locations.get(
            random.nextInt(locations.size())
        );
    }

    /**
     * Generate narration.
     */
    private String generateNarration() {

        List<String> narrations = List.of(
            "Transfer",
            "Payment",
            "Shopping",
            "Airtime Purchase",
            "Food Payment",
            "POS Transaction",
            "Bills Payment"
        );

        return narrations.get(
            random.nextInt(narrations.size())
        );
    }

    /**
     * Random sleep interval.
     */
    private void sleepRandomly() {

        try {

            int sleepTime =
                (random.nextInt(10) + 1) * 1000;

            Thread.sleep(sleepTime);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    /**
     * Convert TransactionDTO to Kafka TransactionEventDTO.
     */
    private TransactionEventDTO convertTransactionToEvent(
        TransactionDTO transaction
    ) {

        TransactionEventDTO event = new TransactionEventDTO();

        event.setTransactionReference(
            transaction.getTransactionReference()
        );

        event.setAmount(
            transaction.getAmount()
        );

        event.setTransactionType(
            transaction.getTransactionType().name()
        );

        event.setStatus(
            transaction.getStatus().name()
        );

        event.setFromAccount(
            transaction.getFromAccount().getAccountNumber()
        );

        event.setToAccount(
            transaction.getToAccount().getAccountNumber()
        );

        event.setDeviceId(
            transaction.getDeviceId()
        );

        event.setIpAddress(
            transaction.getIpAddress()
        );

        event.setLocation(
            transaction.getLocation()
        );

        event.setNarration(
            transaction.getNarration()
        );

        event.setCreatedAt(
            transaction.getCreatedAt()
        );

        return event;
    }


    private void applyFraudScenario(
        TransactionDTO transaction,
        FraudScenario scenario
    ) {

        switch (scenario) {

            case RAPID_VELOCITY -> {

                transaction.setNarration("Rapid POS Transactions");
            }

            case HIGH_AMOUNT -> {

                transaction.setAmount(
                    transaction.getAmount()
                        .multiply(BigDecimal.valueOf(5))
                );

                transaction.setNarration("Large Transfer");
            }

            case IMPOSSIBLE_LOCATION -> {

                transaction.setLocation("Russia");

                transaction.setIpAddress("185.23.44.12");
            }

            case CRYPTO_SCAM -> {

                transaction.setAmount(
                    transaction.getAmount()
                        .multiply(BigDecimal.valueOf(8))
                );

                transaction.setNarration("Bitcoin Purchase");

                transaction.setLocation("China");
            }

            case ACCOUNT_TAKEOVER -> {

                transaction.setDeviceId(generateDeviceId());

                transaction.setLocation("Russia");

                transaction.setIpAddress("201.55.77.12");

                transaction.setAmount(
                    transaction.getAmount()
                        .multiply(BigDecimal.valueOf(10))
                );

                transaction.setNarration("Wallet Drain Attempt");
            }

            default -> {
                // NORMAL
            }
        }
    }

}
