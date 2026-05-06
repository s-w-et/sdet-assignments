package com.wallet.utils;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.MappingBuilder;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.stubbing.StubMapping;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

/**
 * Thin WireMock lifecycle wrapper.
 *
 * All stub definitions live as JSON files under:
 *   src/test/resources/wiremock/mappings/   ← request matchers + response metadata
 *   src/test/resources/wiremock/__files/    ← Handlebars response body templates
 *
 * WireMock loads those files automatically on start(), so there is nothing
 * to register in Java.  Response templating is enabled globally, which means
 * every body file can use Handlebars helpers like {{jsonPath request.body '$.field'}}
 * or {{request.pathSegments.[1]}} without any extra annotation.
 *
 * Lifecycle:
 *   start()  — call once per test class (e.g. @BeforeAll)
 *   reset()  — call between tests; clears request history and restores JSON-backed stubs
 *   stop()   — call in @AfterAll
 *
 * Sentinel IDs:
 *   See WireMockStubConstants for the special IDs that activate specific scenarios
 *   (e.g. "insufficient-balance" as sourceWalletId triggers a 422).
 *
 * Dynamic overrides:
 *   Need a one-off stub that JSON doesn't cover? Use addStub(server().stubFor(...)).
 *   reset() will clean it up afterwards.
 */
public class WireMockUtils {

    private final WireMockServer server;

    public WireMockUtils(int port) {
        server = new WireMockServer(
                WireMockConfiguration.options()
                        .port(port)
                        // load all JSON mappings + __files from the classpath
                        .usingFilesUnderClasspath("wiremock")
                        // apply Handlebars templating to every response — no per-stub annotation needed
                        .globalTemplating(true)
                        .notifier(new com.github.tomakehurst.wiremock.common.ConsoleNotifier(false))
        );
    }

    /** Starts the server and wires the static WireMock client to this port. */
    public void start() {
        server.start();
        WireMock.configureFor("localhost", server.port());
    }

    /**
     * Resets between tests:
     *  - clears the recorded request journal
     *  - removes any programmatic stubs added during the test
     *  - restores all JSON-file-backed stubs (and resets scenario states)
     */
    public void reset() {
        server.resetToDefaultMappings();
        server.resetRequests();
    }

    public void stop() {
        if (server.isRunning()) server.stop();
    }

    /** The base URL test clients should point at. */
    public String baseUrl() {
        return "http://localhost:" + server.port();
    }

    // =========================================================================
    //  Dynamic stub override
    //  Use this when a test needs something the JSON files don't already cover.
    //  reset() will remove it after the test finishes.
    // =========================================================================

    /**
     * Add a one-off stub on top of the JSON-backed defaults.
     * The returned StubMapping can be passed to removeStub() if you want to
     * tear it down before the test ends rather than waiting for reset().
     *
     * Example:
     *   StubMapping s = wireMock.addStub(post(urlEqualTo("/transfers")).willReturn(aResponse().withStatus(503)));
     *   // ... test code ...
     *   wireMock.removeStub(s);
     */
    public StubMapping addStub(MappingBuilder builder) {
        return server.stubFor(builder);
    }

    /** Remove a specific stub that was registered with addStub(). */
    public void removeStub(StubMapping stub) {
        server.removeStubMapping(stub);
    }

    // =========================================================================
    //  Verification helpers
    // =========================================================================

    /** Asserts that POST /transfers was called exactly {@code times}. */
    public void verifyTransferCreatedTimes(int times) {
        server.verify(times, postRequestedFor(urlEqualTo("/transfers")));
    }

    /** Asserts that POST /transfers was sent with the expected idempotency key. */
    public void verifyTransferIdempotencyKey(String expectedKey) {
        server.verify(postRequestedFor(urlEqualTo("/transfers"))
                .withHeader("Idempotency-Key", equalTo(expectedKey)));
    }

    /** Asserts that GET /transfers/{id} was called at least once. */
    public void verifyTransferFetched(String transferId) {
        server.verify(getRequestedFor(urlEqualTo("/transfers/" + transferId)));
    }

    /** Asserts that GET /wallets/{id} was called at least once. */
    public void verifyWalletFetched(String walletId) {
        server.verify(getRequestedFor(urlEqualTo("/wallets/" + walletId)));
    }

    /** Returns true if at least one POST was recorded for the given path. */
    public boolean notificationReceived(String urlPath) {
        return !server.findAll(postRequestedFor(urlEqualTo(urlPath))).isEmpty();
    }

    /** Returns the number of POSTs recorded for the given path. */
    public int notificationCount(String urlPath) {
        return server.findAll(postRequestedFor(urlEqualTo(urlPath))).size();
    }

    /** Raw server access — for anything not covered by the helpers above. */
    public WireMockServer server() {
        return server;
    }
}
