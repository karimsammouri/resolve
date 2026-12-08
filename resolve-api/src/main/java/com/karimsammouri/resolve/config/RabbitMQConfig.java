package com.karimsammouri.resolve.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    // Email notifications
    public static final String EMAIL_EXCHANGE = "resolve.email.exchange";
    public static final String EMAIL_QUEUE = "resolve.email.queue";
    public static final String EMAIL_ROUTING_KEY = "email.notification";

    public static final String EMAIL_DLX = "resolve.email.dlx";
    public static final String EMAIL_DLQ = "resolve.email.dlq";
    public static final String EMAIL_DLQ_ROUTING_KEY = "email.failed";

    // AI responses
    public static final String AI_EXCHANGE = "resolve.ai.exchange";
    public static final String AI_QUEUE = "resolve.ai.queue";
    public static final String AI_ROUTING_KEY = "ai.response";

    public static final String AI_DLX = "resolve.ai.dlx";
    public static final String AI_DLQ = "resolve.ai.dlq";
    public static final String AI_DLQ_ROUTING_KEY = "ai.failed";

    // Email topology
    @Bean
    public DirectExchange emailExchange() {
        return new DirectExchange(EMAIL_EXCHANGE, true, false);
    }

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(EMAIL_QUEUE)
                .deadLetterExchange(EMAIL_DLX)
                .deadLetterRoutingKey(EMAIL_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding emailBinding(@Qualifier("emailQueue") Queue queue,
                                @Qualifier("emailExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(EMAIL_ROUTING_KEY);
    }

    @Bean
    public DirectExchange emailDeadLetterExchange() {
        return new DirectExchange(EMAIL_DLX, true, false);
    }

    @Bean
    public Queue emailDeadLetterQueue() {
        return QueueBuilder.durable(EMAIL_DLQ).build();
    }

    @Bean
    public Binding emailDeadLetterBinding(@Qualifier("emailDeadLetterQueue") Queue queue,
                                          @Qualifier("emailDeadLetterExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(EMAIL_DLQ_ROUTING_KEY);
    }

    // AI topology
    @Bean
    public DirectExchange aiExchange() {
        return new DirectExchange(AI_EXCHANGE, true, false);
    }

    @Bean
    public Queue aiQueue() {
        return QueueBuilder.durable(AI_QUEUE)
                .deadLetterExchange(AI_DLX)
                .deadLetterRoutingKey(AI_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding aiBinding(@Qualifier("aiQueue") Queue queue,
                             @Qualifier("aiExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(AI_ROUTING_KEY);
    }

    @Bean
    public DirectExchange aiDeadLetterExchange() {
        return new DirectExchange(AI_DLX, true, false);
    }

    @Bean
    public Queue aiDeadLetterQueue() {
        return QueueBuilder.durable(AI_DLQ).build();
    }

    @Bean
    public Binding aiDeadLetterBinding(@Qualifier("aiDeadLetterQueue") Queue queue,
                                       @Qualifier("aiDeadLetterExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(AI_DLQ_ROUTING_KEY);
    }

    @Bean
    public JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
