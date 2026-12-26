package com.acciojobs.bookmyshow.support;

import com.acciojobs.bookmyshow.model.BookingConfirmed;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.json.JsonMapper;


@Component
@RequiredArgsConstructor
public class BookingNotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(BookingNotificationPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    @Bean
    NewTopic bookingConfirmedTopic(){
        return TopicBuilder.name(BookingConfirmed.TOPIC).partitions(3).replicas(1).build();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void publish(BookingConfirmed event){
        try {
            kafka.send(BookingConfirmed.TOPIC, event.ref(), json.writeValueAsString(event))
                    .whenComplete((result, failure) -> {
                        if(failure == null){
                            log.info("Published confirmation for booking {}", event.ref());
                        }
                        else log.warn("Could not publish confirmation for booking {}", event.ref(), failure);
                    });
        }
        catch (RuntimeException ex){
            log.warn("Could not publish confirmation for booking {}", event.ref(), ex);
        }
    }

}
