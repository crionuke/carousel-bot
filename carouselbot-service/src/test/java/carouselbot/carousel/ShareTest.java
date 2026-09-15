package carouselbot.carousel;

import carouselbot.BotApiMock;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.card.Delivered;
import carouselbot.card.Invitation;
import carouselbot.card.Language;
import carouselbot.card.Links;
import carouselbot.card.Shared;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.task.Task;
import carouselbot.task.TaskRepository;
import carouselbot.template.Template;
import carouselbot.template.TemplateService;
import carouselbot.telegram.User;
import com.github.tomakehurst.wiremock.matching.MultipartValuePattern;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.aMultipart;
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.notContaining;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class ShareTest {

    static final byte[] PNG = CarouselTest.png(1080, 1350);
    static final long OWNER = 1300;
    static final long STRANGER = 1310;
    static final long ADDRESSED = 1320;
    static final long ANOTHER = 1330;
    static final long TEXT_MESSAGE_ID = 4300;
    static final String TEXT = "a text";
    static final String TITLE = "Привычки";
    static final String MARKED_TITLE = "a <b> & c";
    static final String TEMPLATE = "light";

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Inject
    TaskRepository tasks;

    @Inject
    TemplateService templates;

    @Test
    void aStrangerStartingWithATokenGetsTheCarousel() {
        final var id = drawn(TITLE);
        final var token = token(id);

        sendText(STRANGER, "/start " + token);

        awaitInvitations(STRANGER, 1);
        await().untilAsserted(() -> BotApiMock.server.verify(1, album(STRANGER)
                .withRequestBodyPart(aMultipart().withName("media")
                        .withBody(matchingJsonPath("$[0].caption", equalTo(sharedCaption(id, TITLE, 2)))).build())
                .withRequestBodyPart(aMultipart().withName("01-title.png").withBody(binaryEqualTo(PNG)).build())
                .withRequestBodyPart(aMultipart().withName("02-text.png").withBody(binaryEqualTo(PNG)).build())));
        BotApiMock.server.verify(0, album(STRANGER).withRequestBodyPart(replyToTheText()));
        assertEquals(List.of("/start " + token), texts(STRANGER));
    }

    @Test
    void anUnnamedCarouselIsSharedByNumberWithoutTheText() {
        final var id = drawn(null);

        sendText(ADDRESSED, "/start@carouselbot " + token(id));

        awaitInvitations(ADDRESSED, 1);
        await().untilAsserted(() -> BotApiMock.server.verify(1, album(ADDRESSED)
                .withRequestBodyPart(aMultipart().withName("media")
                        .withBody(matchingJsonPath("$[0].caption",
                                equalTo(new Shared(id, Optional.empty(), 2, links(id)).render(Language.RU))))
                        .withBody(matchingJsonPath("$[0].caption", notContaining(TEXT))).build())));
    }

    @Test
    void theAuthorStartingWithTheirOwnTokenGetsItAgain() {
        final var id = drawn(MARKED_TITLE);

        sendText(OWNER, "/start " + token(id));

        await().untilAsserted(() -> BotApiMock.server.verify(1, album(OWNER)
                .withRequestBodyPart(aMultipart().withName("media")
                        .withBody(matchingJsonPath("$[0].caption", equalTo(sharedCaption(id, MARKED_TITLE, 2))))
                        .build())));
        BotApiMock.server.verify(1, album(OWNER).withRequestBodyPart(replyToTheText())
                .withRequestBodyPart(aMultipart().withName("media").withBody(matchingJsonPath("$[0].caption",
                        equalTo(new Delivered(id, MARKED_TITLE, 2, template(), links(id)).render(Language.RU))))
                .build()));
    }

    @Test
    void anUnknownTokenIsAnsweredWithTheInvitationAlone() {
        sendText(ANOTHER, "/start 0123456789abcdef0123456789abcdef");

        awaitInvitations(ANOTHER, 1);
        BotApiMock.server.verify(0, album(ANOTHER));
    }

    private String sharedCaption(final long id, final String title, final int slides) {
        return new Shared(id, Optional.of(title), slides, links(id)).render(Language.RU);
    }

    private Optional<String> template() {
        return templates.find(TEMPLATE).map(Template::title);
    }

    private Links links(final long id) {
        final var token = token(id);
        return new Links(Optional.of("%s/c/%s".formatted(BotApiMock.SITE_BASE_URL, token)),
                Optional.of("https://t.me/share/url?url=https%%3A%%2F%%2Ft.me%%2F%s%%3Fstart%%3D%s"
                        .formatted(BotApiMock.BOT_USERNAME, token)));
    }

    private long drawn(final String title) {
        final var id = createTask();
        given().get("/tasks/next").then().statusCode(200);
        final var result = given()
                .multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png");
        if (title != null) {
            result.multiPart("title", title, "text/plain; charset=UTF-8");
        }
        result.post("/tasks/" + id + "/result").then().statusCode(202);
        return id;
    }

    private long createTask() {
        return QuarkusTransaction.requiringNew().call(() -> {
            final var author = authors.findByTelegramId(OWNER).orElseGet(() -> {
                final var created = new Author(new User(OWNER, null, null, null, null), OWNER, 0);
                authors.persist(created);
                return created;
            });
            final var message = new Message(author.getId(), OWNER, TEXT_MESSAGE_ID, TEXT, "{}");
            messages.persist(message);
            final var task = new Task(message, TEMPLATE);
            tasks.persist(task);
            return task.getId();
        });
    }

    private String token(final long id) {
        return QuarkusTransaction.requiringNew().call(() -> tasks.findById(id).getToken());
    }

    private List<String> texts(final long telegramId) {
        return QuarkusTransaction.requiringNew().call(() -> messages
                .findByAuthorIdOrderById(authors.findByTelegramId(telegramId).orElseThrow().getId()).stream()
                .map(Message::getText).toList());
    }

    private void awaitInvitations(final long chatId, final int count) {
        await().untilAsserted(() -> BotApiMock.server.verify(count, postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(chatId))))
                .withRequestBody(matchingJsonPath("$.text", equalTo(new Invitation().render(Language.RU))))));
    }

    private static MultipartValuePattern replyToTheText() {
        return aMultipart().withName("reply_parameters")
                .withBody(equalToJson("{\"message_id\":%d}".formatted(TEXT_MESSAGE_ID))).build();
    }

    private RequestPatternBuilder album(final long chatId) {
        return postRequestedFor(urlPathEqualTo("/sendMediaGroup"))
                .withRequestBodyPart(aMultipart().withName("chat_id").withBody(equalTo(String.valueOf(chatId))).build());
    }

    private void sendText(final long telegramId, final String text) {
        final var updateId = BotApiMock.updateIds.incrementAndGet();
        BotApiMock.server.stubFor(get(urlPathEqualTo("/getUpdates"))
                .withQueryParam("offset", equalTo(String.valueOf(updateId)))
                .willReturn(okJson(("{\"ok\":true,\"result\":[{\"update_id\":%d,\"message\":{\"message_id\":%d,"
                        + "\"text\":\"%s\",\"from\":{\"id\":%d},\"chat\":{\"id\":%d,\"type\":\"private\"}}}]}")
                        .formatted(updateId, BotApiMock.messageIds.incrementAndGet(), text, telegramId, telegramId))));
    }
}
