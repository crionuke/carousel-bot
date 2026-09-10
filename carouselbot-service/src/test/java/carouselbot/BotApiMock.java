package carouselbot;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

/** Stands in for the Telegram Bot API so the poller has somewhere harmless to ask for updates. */
public class BotApiMock implements QuarkusTestResourceLifecycleManager {

    public static WireMockServer server;

    @Override
    public Map<String, String> start() {
        server = new WireMockServer(options().dynamicPort());
        server.start();
        server.stubFor(get(urlPathEqualTo("/getUpdates"))
                .willReturn(okJson("{\"ok\":true,\"result\":[]}").withFixedDelay(200)));
        return Map.of("quarkus.rest-client.telegram.url", server.baseUrl());
    }

    @Override
    public void stop() {
        server.stop();
        server = null;
    }
}
