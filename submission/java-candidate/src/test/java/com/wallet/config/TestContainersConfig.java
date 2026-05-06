package com.wallet.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Previously managed a shared PostgreSQL Testcontainer.
 * Testcontainers have been removed — the database is now expected to be provided
 * externally (local Docker, CI service, staging DB, etc.).
 *
 * Configure the database via {@code application.yml} or environment variables:
 *   DB_URL      = jdbc:postgresql://host:5432/wallet_test
 *   DB_USER     = postgres
 *   DB_PASSWORD = postgres
 *
 * All values are loaded through {@link TestConfig} / {@link ConfigLoader}.
 */
public final class TestContainersConfig {

    private static final Logger log = LoggerFactory.getLogger(TestContainersConfig.class);

    private TestContainersConfig() {}

    // ── Testcontainers PostgreSQL container — commented out ───────────────────
    //
    // private static final PostgreSQLContainer<?> POSTGRES =
    //         new PostgreSQLContainer<>("postgres:16-alpine")
    //                 .withDatabaseName("wallet_test")
    //                 .withUsername("wallet")
    //                 .withPassword("wallet")
    //                 .withReuse(true);
    //
    // static {
    //     try {
    //         log.info("Starting PostgreSQL container...");
    //         POSTGRES.start();
    //         applySchema();
    //     } catch (Exception e) {
    //         log.error("CRITICAL: Docker environment not ready! Check if Docker Desktop is running.");
    //         throw new ExceptionInInitializerError(
    //                 "Testcontainers failed to start. Tip: Run 'docker ps' or set " +
    //                 "TESTCONTAINERS_RYUK_DISABLED=true. Original error: " + e.getMessage());
    //     }
    // }
    //
    // public static PostgreSQLContainer<?> getPostgres() { return POSTGRES; }
    // ─────────────────────────────────────────────────────────────────────────

    /** Returns the JDBC URL from {@code application.yml} / env ({@code DB_URL}). */
    public static String getJdbcUrl()  { return TestConfig.DB_URL; }

    /** Returns the DB username from {@code application.yml} / env ({@code DB_USER}). */
    public static String getUser()     { return TestConfig.DB_USER; }

    /** Returns the DB password from {@code application.yml} / env ({@code DB_PASSWORD}). */
    public static String getPassword() { return TestConfig.DB_PASSWORD; }

    // ── Schema bootstrap — kept for reference, run manually if needed ─────────
    //
    // public static void applySchema() {
    //     try (Connection conn = DriverManager.getConnection(getJdbcUrl(), getUser(), getPassword());
    //          Statement stmt = conn.createStatement()) {
    //         String schema = readResource("/db/schema.sql");
    //         stmt.execute(schema);
    //         log.info("Schema applied to test database");
    //     } catch (Exception e) {
    //         throw new RuntimeException("Failed to apply schema to test container", e);
    //     }
    // }
    //
    // private static String readResource(String path) throws Exception {
    //     var url = TestContainersConfig.class.getResourceAsStream(path);
    //     if (url == null) throw new RuntimeException("Resource not found: " + path);
    //     return new String(url.readAllBytes());
    // }
    // ─────────────────────────────────────────────────────────────────────────
}
