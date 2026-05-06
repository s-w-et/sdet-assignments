package com.wallet.tests.infra;

import com.wallet.config.TestConfig;
import com.wallet.utils.KafkaTestUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link KafkaTestUtils}.
 *
 * <p>Kafka broker is expected to be running and reachable at the address configured in
 * {@code application.yml} (key: {@code kafka.bootstrap-servers}) or the
 * {@code KAFKA_BOOTSTRAP_SERVERS} environment variable.
 *
 * <p>Default: {@code localhost:9092}
 */
public class KafkaTestUtilsTest {

    private static final String TOPIC = TestConfig.KAFKA_TOPIC;
    private static KafkaTestUtils kafkaTestUtils;

    @BeforeAll
    static void setup() {
        kafkaTestUtils = new KafkaTestUtils(TestConfig.KAFKA_BOOTSTRAP_SERVERS, TOPIC);
    }

    @AfterAll
    static void teardown() {
        kafkaTestUtils.close();
    }

    @Test
    void pollForMessage_returnsNullWhenNoMessage() {
        ConsumerRecord<String, String> record = kafkaTestUtils.pollForMessage(Duration.ofSeconds(1));
        assertThat(record).isNull();
    }

    @Test
    void pollForMessage_returnsMessageWhenProduced() throws Exception {
        Properties producerProps = new Properties();
        producerProps.put("bootstrap.servers", TestConfig.KAFKA_BOOTSTRAP_SERVERS);
        producerProps.put("key.serializer",   "org.apache.kafka.common.serialization.StringSerializer");
        producerProps.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(producerProps)) {
            producer.send(new ProducerRecord<>(TOPIC, "key", "value")).get();
        }

        ConsumerRecord<String, String> record = kafkaTestUtils.pollForMessage(Duration.ofSeconds(5));
        assertThat(record).isNotNull();
        assertThat(record.value()).isEqualTo("value");
    }
}
