package com.wallet.config;


/*
 * @see ConfigLoader
 */
public final class TestConfig {

    private TestConfig() {
    }

    /**
     * Base URL of the Wallet Transfer Service under test.
     */
    public static final String SERVICE_BASE_URL =
            ConfigLoader.get("service.base-url", "http://localhost:8080");

    /**
     * JDBC URL for the database used for DB-level assertions.
     */
    public static final String DB_URL =
            ConfigLoader.get("db.url", "jdbc:postgresql://localhost:5432/wallet_test");

    public static final String DB_USER =
            ConfigLoader.get("db.username", "postgres");

    public static final String DB_PASSWORD =
            ConfigLoader.get("db.password", "postgres");

    /**
     * Kafka bootstrap servers (host:port) used by Kafka utility tests.
     */
    public static final String KAFKA_BOOTSTRAP_SERVERS =
            ConfigLoader.get("kafka.bootstrap-servers", "localhost:9092");

    /**
     * Kafka topic used in Kafka utility tests.
     */
    public static final String KAFKA_TOPIC =
            ConfigLoader.get("kafka.topic", "wallet-events");

    /**
     * Default currency used in test data.
     */
    public static final String DEFAULT_CURRENCY =
            ConfigLoader.get("test.currency", "AED");

    /**
     * Timeout (ms) used in retry/polling helpers.
     */
    public static final long RETRY_TIMEOUT_MS =
            Long.parseLong(ConfigLoader.get("test.retry.timeout-ms", "5000"));

    public static final long RETRY_INTERVAL_MS =
            Long.parseLong(ConfigLoader.get("test.retry.interval-ms", "200"));

    /**
     * Thread count for concurrency tests.
     */
    public static final int CONCURRENCY_THREADS =
            Integer.parseInt(ConfigLoader.get("test.concurrency.threads", "10"));
}
