package com.manikesh.bookmyairline.booking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BookingEventPublisher {
    static final String TOPIC = "booking-confirmed";
    private static final Logger log = LoggerFactory.getLogger(BookingEventPublisher.class);
    private final KafkaTemplate<String, Object> kafka;

    public BookingEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    /** Runs after commit, so a rolled-back booking never sends an event. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(BookingConfirmed event) {
        try {
            kafka.send(TOPIC, event.bookingId().toString(), event).whenComplete((result, error) -> {
                if (error != null) {
                    log.error("Could not publish booking {}", event.bookingId(), error);
                }
            });
        } catch (RuntimeException e) {
            log.error("Could not publish booking {}", event.bookingId(), e);
        }
    }
}
