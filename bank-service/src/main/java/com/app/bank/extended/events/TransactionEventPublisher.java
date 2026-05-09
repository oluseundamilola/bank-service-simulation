package com.app.bank.extended.events;


import com.app.bank.extended.DTOs.TransactionEventDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionEventPublisher {

    private static final String TOPIC_NAME = "transactions";

    private final KafkaTemplate<String, TransactionEventDTO> kafkaTemplate;

    /**
     * Publish transaction event to Kafka.
     */
    public void publishTransaction(
        TransactionEventDTO event
    ) {

        try {

            kafkaTemplate.send(
                TOPIC_NAME,
                event.getTransactionReference(), // message key
                event
            );

            log.info(
                "[KAFKA-PUBLISHER] Transaction event published successfully | Ref: {}",
                event.getTransactionReference()
            );

        } catch (Exception e) {

            log.error(
                "[KAFKA-PUBLISHER] Failed to publish transaction event | Ref: {}",
                event.getTransactionReference(),
                e
            );
        }
    }
}
