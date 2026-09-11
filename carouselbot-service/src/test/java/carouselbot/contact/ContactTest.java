package carouselbot.contact;

import carouselbot.BotApiMock;
import carouselbot.text.TextService;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class ContactTest {

    @Test
    void contactCommandReportsTheContact() {
        sendText(500, "/contact");

        awaitReply(500, ContactService.CONTACT.formatted(BotApiMock.CONTACT_TEXT));
    }

    @Test
    void contactCommandCarriesTheBotName() {
        sendText(501, "/contact@carouselbot");

        awaitReply(501, ContactService.CONTACT.formatted(BotApiMock.CONTACT_TEXT));
    }

    @Test
    void contactedIsNoContactCommandButAText() {
        sendText(502, "/contacted");

        awaitReply(502, TextService.CONFIRMATION);
        awaitReply(502, ContactService.CONTACT.formatted(BotApiMock.CONTACT_TEXT), 0);
    }

    @Test
    void anUnsetOrBlankContactIsSaidPlainly() {
        assertEquals(ContactService.NO_CONTACT, reply(null));
        assertEquals(ContactService.NO_CONTACT, reply(" "));
    }

    // The configured contact comes from BotApiMock, so an unset one is built by hand; reply() sends nothing.
    private String reply(final String configured) {
        return new ContactService(() -> Optional.ofNullable(configured), null).reply();
    }

    private void sendText(final long telegramId, final String text) {
        final var messageId = BotApiMock.messageIds.incrementAndGet();
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        BotApiMock.server.stubFor(get(urlPathEqualTo("/getUpdates"))
                .withQueryParam("offset", equalTo(String.valueOf(updateId)))
                .willReturn(okJson("{\"ok\":true,\"result\":[%s]}".formatted(
                        ("{\"update_id\":%d,\"message\":{\"message_id\":%d,\"text\":\"%s\","
                                + "\"from\":{\"id\":%d},\"chat\":{\"id\":%d,\"type\":\"private\"}}}")
                                .formatted(updateId, messageId, text, telegramId, telegramId)))));
    }

    private void awaitReply(final long chatId, final String text) {
        awaitReply(chatId, text, 1);
    }

    private void awaitReply(final long chatId, final String text, final int count) {
        await().untilAsserted(() -> BotApiMock.server.verify(count,
                postRequestedFor(urlPathEqualTo("/sendMessage"))
                        .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                        .withRequestBody(matchingJsonPath("$.text", equalTo(text)))));
    }
}
