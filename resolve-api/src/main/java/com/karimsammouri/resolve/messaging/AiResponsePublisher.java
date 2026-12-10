package com.karimsammouri.resolve.messaging;

import com.karimsammouri.resolve.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AiResponsePublisher {
    private static final Logger log = LoggerFactory.getLogger(AiResponsePublisher.class);

    private final boolean aiInitialResponseEnabled;
    private final RabbitTemplate rabbitTemplate;

    public AiResponsePublisher(@Value("${resolve.ai.initial-response.enabled:true}") boolean aiInitialResponseEnabled,
                               RabbitTemplate rabbitTemplate) {
        this.aiInitialResponseEnabled = aiInitialResponseEnabled;
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(AiResponseRequest request) {
        if (!aiInitialResponseEnabled) {
            return;
        }

        CorrelationData correlationData = new CorrelationData(UUID.randomUUID().toString());

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.AI_EXCHANGE,
                    RabbitMQConfig.AI_ROUTING_KEY,
                    request,
                    correlationData);

            correlationData.getFuture().whenComplete((confirm, ex) -> {
                if (ex != null || confirm == null || !confirm.ack()) {
                    log.error("RabbitMQ failed to confirm AI request for ticket #{}", request.ticketId(), ex);
                } else if (correlationData.getReturned() != null) {
                    log.error("RabbitMQ could not route AI request for ticket #{}", request.ticketId());
                }
            });
        } catch (AmqpException ex) {
            log.error("Failed to publish AI request for ticket #{}", request.ticketId(), ex);
        }
    }
}
