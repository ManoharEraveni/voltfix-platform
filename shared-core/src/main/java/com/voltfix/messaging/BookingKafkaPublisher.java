package com.voltfix.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BookingKafkaPublisher {
    private static final Logger log = LoggerFactory.getLogger(BookingKafkaPublisher.class);

    private final KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate;
    private final String topic;

    public BookingKafkaPublisher(
            KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate,
            @Value("${voltfix.kafka.booking-created-topic:voltfix.booking.created}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(BookingCreatedEvent event) {
        try {
            kafkaTemplate.send(topic, event.bookingCode(), event)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Failed to publish booking-created event for {}", event.bookingCode(), error);
                        } else {
                            log.debug("Published booking-created event for {} to {}", event.bookingCode(), topic);
                        }
                    });
        } catch (RuntimeException error) {
            // Kafka is an integration, so an outage must not undo an already committed booking.
            log.error("Failed to publish booking-created event for {}", event.bookingCode(), error);
        }
    }
}
