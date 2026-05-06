package com.wallet.tests.infra;

import com.wallet.utils.WireMockUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

public class WireMockUtilsTest {

    private static WireMockUtils wireMockUtils;
    private static final int PORT = 8089;
    private static final String NOTIFY_PATH = "/notify";

    @BeforeAll
    static void setup() {
        wireMockUtils = new WireMockUtils(PORT);
        wireMockUtils.start();
        //wireMockUtils.stubNotificationEndpoint(NOTIFY_PATH, 200);
    }

    @AfterAll
    static void teardown() {
        wireMockUtils.stop();
    }

    @Test
    void notificationReceived_returnsFalseWhenNoNotification() {
        assertThat(wireMockUtils.notificationReceived(NOTIFY_PATH)).isFalse();
    }

    @Test
    void notificationReceived_returnsTrueWhenNotificationSent() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI("http://localhost:" + PORT + NOTIFY_PATH))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        client.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(wireMockUtils.notificationReceived(NOTIFY_PATH)).isTrue();
    }
}

