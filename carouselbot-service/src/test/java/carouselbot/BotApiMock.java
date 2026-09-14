package carouselbot;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.extension.ResponseDefinitionTransformerV2;
import com.github.tomakehurst.wiremock.http.ResponseDefinition;
import com.github.tomakehurst.wiremock.stubbing.ServeEvent;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

public class BotApiMock implements QuarkusTestResourceLifecycleManager {

    public static final long ADMIN_TELEGRAM_ID = 1;
    public static final long SECOND_ADMIN_TELEGRAM_ID = 2;
    public static final long TEMPLATE_AUTHOR_TELEGRAM_ID = 3;
    public static final long THIRD_ADMIN_TELEGRAM_ID = 4;
    public static final String CONTACT_TEXT = "@carouselbot_admin";
    public static final String SITE_BASE_URL = "https://carousel.test";
    public static final String BOT_USERNAME = "carouselbot_test_bot";

    public static final AtomicLong updateIds = new AtomicLong();
    public static final AtomicLong messageIds = new AtomicLong();

    public static WireMockServer server;

    @Override
    public Map<String, String> start() {
        server = new WireMockServer(options().dynamicPort().extensions(new SentMessage()));
        server.start();
        server.stubFor(get(urlPathEqualTo("/getUpdates")).atPriority(10)
                .willReturn(okJson("{\"ok\":true,\"result\":[]}").withFixedDelay(200)));
        server.stubFor(post(urlPathEqualTo("/sendMessage"))
                .willReturn(okJson("").withTransformers(SentMessage.NAME)));
        server.stubFor(post(urlPathEqualTo("/sendMediaGroup"))
                .willReturn(okJson("{\"ok\":true,\"result\":[]}")));
        server.stubFor(post(urlPathEqualTo("/editMessageText"))
                .willReturn(okJson("").withTransformers(SentMessage.NAME)));
        server.stubFor(post(urlPathEqualTo("/answerCallbackQuery")).willReturn(okJson("{\"ok\":true,\"result\":true}")));
        server.stubFor(post(urlPathEqualTo("/deleteMessage")).willReturn(okJson("{\"ok\":true,\"result\":true}")));
        return Map.of("quarkus.rest-client.telegram.url", server.baseUrl(),
                "admin.telegram-ids", ADMIN_TELEGRAM_ID + "," + SECOND_ADMIN_TELEGRAM_ID + ","
                        + THIRD_ADMIN_TELEGRAM_ID,
                "balance.initial", "10",
                "contact.text", CONTACT_TEXT,
                "site.base-url", SITE_BASE_URL,
                "telegram.bot-username", BOT_USERNAME);
    }

    @Override
    public void stop() {
        server.stop();
        server = null;
    }

    static class SentMessage implements ResponseDefinitionTransformerV2 {

        static final String NAME = "sent-message";

        @Override
        public ResponseDefinition transform(final ServeEvent serveEvent) {
            return ResponseDefinitionBuilder.like(serveEvent.getResponseDefinition())
                    .withBody("{\"ok\":true,\"result\":{\"message_id\":%d}}".formatted(messageIds.incrementAndGet()))
                    .build();
        }

        @Override
        public String getName() {
            return NAME;
        }

        @Override
        public boolean applyGlobally() {
            return false;
        }
    }
}
