package com.karimsammouri.resolve.messaging;

import com.karimsammouri.resolve.config.RabbitMQConfig;
import com.karimsammouri.resolve.service.AiTicketResponseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AiResponseConsumer {
    private static final Logger log = LoggerFactory.getLogger(AiResponseConsumer.class);

    private final AiTicketResponseService aiTicketResponseService;

    public AiResponseConsumer(AiTicketResponseService aiTicketResponseService) {
        this.aiTicketResponseService = aiTicketResponseService;
    }

    @RabbitListener(queues = RabbitMQConfig.AI_QUEUE)
    public void consume(AiResponseRequest request) {
        log.info("Received AI response request for ticket #{}", request.ticketId());

        String response = aiTicketResponseService.generateResponse(
                request.organizationId(),
                request.subject(),
                request.customerMessage());

        aiTicketResponseService.saveResponse(request.ticketId(), response);

        log.info("Saved AI response for ticket #{}", request.ticketId());
    }
}
