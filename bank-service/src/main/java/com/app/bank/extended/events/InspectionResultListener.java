package com.app.bank.extended.events;


import com.app.bank.domain.enumeration.TransactionStatus;
import com.app.bank.extended.DTOs.InspectionResultDTO;
import com.app.bank.extended.utils.BankAccountUtils;
import com.app.bank.service.TransactionService;
import com.app.bank.service.dto.TransactionDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class InspectionResultListener {
    private final BankAccountUtils utils;
    private final TransactionService transactionService;


    @KafkaListener(
        topics = "inspected-transactions",
        groupId = "bank-service-group"
    )
    public void consumeInspectionResult(
        InspectionResultDTO result
    ) {

        try {

            log.info(
                "[BANK-SERVICE] Inspection received | Ref: {} | Blocked: {}",
                result.getTransactionReference(),
                result.isBlocked()
            );

            if (result.isBlocked()) {

                TransactionDTO transaction =
                    utils.findTransactionByRef(
                        result.getTransactionReference()
                    );

                transaction.setIsBlocked(true);
                transaction.setStatus(
                    TransactionStatus.BLOCKED
                );

                transactionService.save(transaction);

                log.warn(
                    "[BANK-SERVICE] Transaction BLOCKED | Ref: {}",
                    result.getTransactionReference()
                );
            }else{
                //go on to credit and debit logic
            }

        } catch (Exception e) {

            log.error(
                "[BANK-SERVICE] Failed to process inspection result",
                e
            );
        }
    }
}
