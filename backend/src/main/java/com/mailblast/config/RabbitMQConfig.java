package com.mailblast.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ topology configuration.
 *
 * Topology:
 *
 *   campaign.exchange (direct)
 *       └── campaign.queue  ──→ [Worker consumes here]
 *               │ (on rejection / max retries)
 *               ▼
 *   campaign.dl.exchange (direct)
 *       └── campaign.dlq  ──→ [Manual inspection / replay]
 *
 * Message format: JSON (Jackson2JsonMessageConverter)
 * Dead-letter policy: messages rejected 3 times go to DLQ.
 * TTL: messages expire after 24h if not consumed.
 */
@Configuration
public class RabbitMQConfig {

    // ── Queue & Exchange names ────────────────────────────────────────────────
    public static final String CAMPAIGN_EXCHANGE    = "campaign.exchange";
    public static final String CAMPAIGN_QUEUE       = "campaign.queue";
    public static final String CAMPAIGN_ROUTING_KEY = "campaign.send";

    public static final String CAMPAIGN_DL_EXCHANGE    = "campaign.dl.exchange";
    public static final String CAMPAIGN_DLQ            = "campaign.dlq";
    public static final String CAMPAIGN_DL_ROUTING_KEY = "campaign.dead";

    // ── Exchanges ─────────────────────────────────────────────────────────────

    @Bean
    public DirectExchange campaignExchange() {
        return new DirectExchange(CAMPAIGN_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange campaignDeadLetterExchange() {
        return new DirectExchange(CAMPAIGN_DL_EXCHANGE, true, false);
    }

    // ── Queues ────────────────────────────────────────────────────────────────

    @Bean
    public Queue campaignQueue() {
        return QueueBuilder.durable(CAMPAIGN_QUEUE)
            .withArgument("x-dead-letter-exchange",    CAMPAIGN_DL_EXCHANGE)
            .withArgument("x-dead-letter-routing-key", CAMPAIGN_DL_ROUTING_KEY)
            .withArgument("x-message-ttl",             86_400_000)  // 24h TTL
            .build();
    }

    @Bean
    public Queue campaignDeadLetterQueue() {
        return QueueBuilder.durable(CAMPAIGN_DLQ).build();
    }

    // ── Bindings ──────────────────────────────────────────────────────────────

    @Bean
    public Binding campaignBinding(Queue campaignQueue, DirectExchange campaignExchange) {
        return BindingBuilder.bind(campaignQueue).to(campaignExchange).with(CAMPAIGN_ROUTING_KEY);
    }

    @Bean
    public Binding campaignDlqBinding(Queue campaignDeadLetterQueue,
                                       DirectExchange campaignDeadLetterExchange) {
        return BindingBuilder.bind(campaignDeadLetterQueue)
            .to(campaignDeadLetterExchange)
            .with(CAMPAIGN_DL_ROUTING_KEY);
    }

    // ── Serialization ─────────────────────────────────────────────────────────

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                          MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        template.setMandatory(true);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setDefaultRequeueRejected(false);  // Send to DLQ instead of requeuing
        factory.setConcurrentConsumers(2);
        factory.setMaxConcurrentConsumers(5);
        return factory;
    }
}
