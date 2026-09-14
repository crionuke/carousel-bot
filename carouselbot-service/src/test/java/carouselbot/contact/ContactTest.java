package carouselbot.contact;

import carouselbot.BotApiMock;
import carouselbot.card.Confirmation;
import carouselbot.card.Contact;
import carouselbot.card.Language;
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

        awaitReply(500, contact());
    }

    @Test
    void contactCommandCarriesTheBotName() {
        sendText(501, "/contact@carouselbot");

        awaitReply(501, contact());
    }

    @Test
    void contactedIsNoContactCommandButAText() {
        sendText(502, "/contacted");

        awaitReply(502, new Confirmation().render(Language.RU));
        awaitReply(502, contact(), 0);
    }

    @Test
    void anUnsetOrBlankContactIsSaidPlainly() {
        assertEquals(new Contact(Optional.empty()), configuredWith(null).card());
        assertEquals(new Contact(Optional.empty()), configuredWith(" ").card());
    }

    private static String contact() {
        return new Contact(Optional.of(BotApiMock.CONTACT_TEXT)).render(Language.RU);
    }

    private static ContactService configuredWith(final String text) {
        return new ContactService(() -> Optional.ofNullable(text), null);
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
