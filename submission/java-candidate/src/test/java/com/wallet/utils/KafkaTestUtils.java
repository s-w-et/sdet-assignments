package com.wallet.utils;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

/**
 * Thin Kafka consumer wrapper used in infrastructure tests.
 *
 * Previously accepted a {@code KafkaContainer}; now accepts a plain bootstrap-servers
 * string so the consumer can target any Kafka broker — local, CI service, or cloud.
 * Configure via {@code KAFKA_BOOTSTRAP_SERVERS} env var / {@code application.yml}.
 */
public class KafkaTestUtils {

    // private final KafkaContainer kafka;   // Testcontainers removed
    private final String bootstrapServers;
    private final String topic;
    private KafkaConsumer<String, String> consumer;

    /**
     * @param bootstrapServers  Kafka bootstrap address, e.g. {@code localhost:9092}
     * @param topic             Topic to subscribe to
     */
    public KafkaTestUtils(String bootstrapServers, String topic) {
        this.bootstrapServers = bootstrapServers;
        this.topic = topic;

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-" + System.nanoTime());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,   StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList(topic));
    }

    public ConsumerRecord<String, String> pollForMessage(Duration timeout) {
        var records = consumer.poll(timeout);
        if (!records.isEmpty()) {
            return records.iterator().next();
        }
        return null;
    }

    public void close() {
        if (consumer != null) consumer.close();
    }
}
