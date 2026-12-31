package com.manikesh.bookmyairline.booking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.stereotype.Component;

@Component
public class BookingNotificationListener {
    private static final Logger log = LoggerFactory.getLogger(BookingNotificationListener.class);

    @Bean
    static NewTopic bookingConfirmedTopic() {
        return TopicBuilder.name(BookingEventPublisher.TOPIC).partitions(3).replicas(1).build();
    }

    /** Three consumer threads, one per partition. */
    @KafkaListener(topics = BookingEventPublisher.TOPIC, groupId = "notifications", concurrency = "3")
    public void onConfirmed(BookingConfirmed event) {
        // TODO: send the email here with JavaMailSender.
        log.info("Notification queued for booking {}", event.bookingId());
    }
}
