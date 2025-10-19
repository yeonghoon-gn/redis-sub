package com.redis.event.redissub;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisClusterConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.Subscription;

import java.time.Duration;

@Slf4j
@Configuration
public class RedisConfig {

    @Value( "${spring.data.redis.host}")
    private String host;
    @Value( "${spring.data.redis.port}")
    private int port;

    @Value("${consumer.name}")
    private String consumerName;

    public static final String STREAM_KEY = "event-stream";
    private static final String GROUP = "event-group";
    private static final String CONSUMER = "event-consumer-1";

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisClusterConfiguration redisClusterConfiguration = new RedisClusterConfiguration();
        redisClusterConfiguration.clusterNode(host, port);
        return new LettuceConnectionFactory(redisClusterConfiguration);
    }

    @Bean
    public StreamMessageListenerContainer<String, ObjectRecord<String, String>> streamMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            EventStreamListener eventStreamListener
            ) {
        StreamMessageListenerContainer<String, ObjectRecord<String, String>> container = StreamMessageListenerContainer.create(
                connectionFactory,
                StreamMessageListenerContainer.StreamMessageListenerContainerOptions.builder()
                        .targetType(String.class)
                        .pollTimeout(Duration.ofSeconds(2))
                        .build());

        Subscription subscription = container.receiveAutoAck(
                Consumer.from(GROUP, consumerName),
                StreamOffset.create(STREAM_KEY, ReadOffset.lastConsumed()),
                eventStreamListener
        );

        log.info("Subscribed to stream '{}' with group '{}' and consumer '{}'", STREAM_KEY, GROUP, consumerName);
        container.start();
        return container;
    }

}
