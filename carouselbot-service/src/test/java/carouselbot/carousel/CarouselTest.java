package carouselbot.carousel;

import carouselbot.BotApiMock;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.card.Delivered;
import carouselbot.card.Failed;
import carouselbot.card.Language;
import carouselbot.card.Links;
import carouselbot.card.Refused;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.servicemessage.ServiceMessageRepository;
import carouselbot.task.Task;
import carouselbot.task.TaskRepository;
import carouselbot.task.TaskService;
import carouselbot.template.Template;
import carouselbot.template.TemplateService;
import carouselbot.telegram.Html;
import carouselbot.telegram.User;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static carouselbot.WorkerApi.worker;
import static com.github.tomakehurst.wiremock.client.WireMock.aMultipart;
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class CarouselTest {

    static final byte[] PNG = png(1080, 1350);
    static final long TELEGRAM_ID = 950;
    static final long CHAT_ID = 951;
    static final long UNREACHABLE_CHAT_ID = 952;
    static final long TEXT_MESSAGE_ID = 4242;
    static final long ALBUM_NOTICE_ID = 7001;
    static final long FAILURE_NOTICE_ID = 7002;
    static final long REFUSED_NOTICE_ID = 7003;
    static final String TEMPLATE = "light";
    static final String TITLE = "a worker title";

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Inject
    TaskRepository tasks;

    @Inject
    TaskService taskService;

    @Inject
    ServiceMessageRepository serviceMessages;

    @Inject
    TemplateService templates;

    @Test
    void carouselIsSentAsAnAlbumInReplyToTheText() {
        final var id = createTask(CHAT_ID);
        worker().get("/tasks/next").then().statusCode(200);
        final var notices = notices();
        final var scheduled = scheduled();

        worker().multiPart("title", TITLE)
                .multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", png(1080, 1350), "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        BotApiMock.server.verify(1, album(CHAT_ID)
                .withRequestBodyPart(aMultipart().withName("reply_parameters")
                        .withBody(equalToJson("{\"message_id\":%d}".formatted(TEXT_MESSAGE_ID))).build())
                .withRequestBodyPart(aMultipart().withName("media").withBody(equalToJson(("[{\"type\":\"photo\","
                        + "\"media\":\"attach://01-title.png\",\"caption\":\"%s\",\"parse_mode\":\"HTML\"},"
                        + "{\"type\":\"photo\",\"media\":\"attach://02-text.png\"}]")
                        .formatted(json(caption(id, TITLE, 2))))).build())
                .withRequestBodyPart(aMultipart().withName("01-title.png").withBody(binaryEqualTo(PNG)).build())
                .withRequestBodyPart(aMultipart().withName("02-text.png").withBody(binaryEqualTo(PNG)).build()));
        assertEquals(notices, notices());
        assertEquals(scheduled, scheduled());
    }

    @Test
    void aBlankTitleLeavesTheHeadOfTheTextInTheCaption() {
        final var id = createTask(CHAT_ID);
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("title", " ")
                .multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        BotApiMock.server.verify(1, album(CHAT_ID).withRequestBodyPart(aMultipart().withName("media")
                .withBody(matchingJsonPath("$[0].caption", equalTo(caption(id, "a text", 2)))).build()));
    }

    @Test
    void theCaptionCarriesTheLinkAndNoMessageFollows() {
        final var id = createTask(CHAT_ID);
        worker().get("/tasks/next").then().statusCode(200);
        final var notices = notices();

        worker().multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        BotApiMock.server.verify(1, album(CHAT_ID).withRequestBodyPart(aMultipart().withName("media")
                .withBody(matchingJsonPath("$[0].caption", containing(links(id).text(Language.RU)))).build()));
        assertEquals(notices, notices());
    }

    @Test
    void aTitleWithMarkupIsEscapedInTheCaption() {
        final var id = createTask(CHAT_ID, "a <b> & c");
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        BotApiMock.server.verify(1, album(CHAT_ID).withRequestBodyPart(aMultipart().withName("media")
                .withBody(matchingJsonPath("$[0].caption", equalTo(caption(id, "a <b> & c", 2)))).build()));
    }

    @Test
    void aFailedTaskCarriesNoToken() {
        final var id = createTask(CHAT_ID);
        worker().get("/tasks/next").then().statusCode(200);

        worker().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(202);

        assertNull(token(id));
    }

    @Test
    void theAlbumDeletesTheNoticeOfTheTask() {
        final var id = createTask(CHAT_ID);
        attachNotice(id, CHAT_ID, ALBUM_NOTICE_ID);
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        BotApiMock.server.verify(1, deletion(CHAT_ID, ALBUM_NOTICE_ID));
        assertEquals(0, scheduled(CHAT_ID, ALBUM_NOTICE_ID));
    }

    @Test
    void theFailureNoticeDeletesTheNoticeOfTheTask() {
        final var id = createTask(CHAT_ID);
        attachNotice(id, CHAT_ID, FAILURE_NOTICE_ID);
        worker().get("/tasks/next").then().statusCode(200);

        worker().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(202);

        BotApiMock.server.verify(1, deletion(CHAT_ID, FAILURE_NOTICE_ID));
        assertEquals(0, scheduled(CHAT_ID, FAILURE_NOTICE_ID));
    }

    @Test
    void albumTelegramRefusesLeavesTheTaskDoneAndTheNotice() {
        BotApiMock.server.stubFor(post(urlPathEqualTo("/sendMediaGroup")).atPriority(1)
                .withMultipartRequestBody(aMultipart().withName("chat_id")
                        .withBody(equalTo(String.valueOf(UNREACHABLE_CHAT_ID))))
                .willReturn(serverError()));
        final var id = createTask(UNREACHABLE_CHAT_ID);
        attachNotice(id, UNREACHABLE_CHAT_ID, REFUSED_NOTICE_ID);
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        BotApiMock.server.verify(1, album(UNREACHABLE_CHAT_ID));
        worker().get("/tasks").then().body("find { it.id == %d }.status".formatted(id), is("DONE"));
        BotApiMock.server.verify(0, deletion(UNREACHABLE_CHAT_ID, REFUSED_NOTICE_ID));
        assertEquals(1, scheduled(UNREACHABLE_CHAT_ID, REFUSED_NOTICE_ID));
    }

    @Test
    void failureIsReportedInReplyToTheTextWithoutTheReason() {
        final var id = createTask(CHAT_ID);
        worker().get("/tasks/next").then().statusCode(200);
        final var scheduled = scheduled();

        worker().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(202);

        BotApiMock.server.verify(1, failureNotice(id));
        assertEquals(scheduled, scheduled());
    }

    @Test
    void refusalIsReportedInReplyToTheTextWithTheRefusalCard() {
        final var id = createTask(CHAT_ID);
        worker().get("/tasks/next").then().statusCode(200);
        final var scheduled = scheduled();

        worker().contentType("application/json").body("{}").post("/tasks/" + id + "/refusal")
                .then().statusCode(202);

        BotApiMock.server.verify(1, refusalNotice());
        BotApiMock.server.verify(0, failureNotice(id));
        assertEquals(scheduled, scheduled());
    }

    @Test
    void rejectedResultIsReportedAsAFailure() {
        final var id = createTask(CHAT_ID);
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("slides", "01-title.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(400);

        BotApiMock.server.verify(1, failureNotice(id));
        BotApiMock.server.verify(0, album(CHAT_ID).withRequestBodyPart(aMultipart().withName("media")
                .withBody(matchingJsonPath("$[0].caption",
                        containing(new Delivered(id, "", 1, template(), links(id)).detail(Language.RU)))).build()));
    }

    private String caption(final long id, final String title, final int slides) {
        return new Delivered(id, title, slides, template(), links(id)).render(Language.RU);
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

    private static String json(final String value) {
        return value.replace("\"", "\\\"").replace("\n", "\\n");
    }

    private String token(final long id) {
        return QuarkusTransaction.requiringNew().call(() -> tasks.findById(id).getToken());
    }

    private long scheduled() {
        return QuarkusTransaction.requiringNew().call(() -> serviceMessages.count("chatId", CHAT_ID));
    }

    private long scheduled(final long chatId, final long messageId) {
        return QuarkusTransaction.requiringNew()
                .call(() -> serviceMessages.count("chatId = ?1 and telegramMessageId = ?2", chatId, messageId));
    }

    private void attachNotice(final long id, final long chatId, final long messageId) {
        taskService.attachNotice(id, messageId);
        QuarkusTransaction.requiringNew()
                .run(() -> serviceMessages.schedule(chatId, messageId, Instant.now().plus(Duration.ofMinutes(5))));
    }

    private RequestPatternBuilder deletion(final long chatId, final long messageId) {
        return postRequestedFor(urlPathEqualTo("/deleteMessage"))
                .withRequestBody(equalToJson("{\"chat_id\":%d,\"message_id\":%d}".formatted(chatId, messageId)));
    }

    private int notices() {
        return BotApiMock.server.countRequestsMatching(postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(CHAT_ID))))
                .build()).getCount();
    }

    private RequestPatternBuilder album(final long chatId) {
        return postRequestedFor(urlPathEqualTo("/sendMediaGroup"))
                .withRequestBodyPart(aMultipart().withName("chat_id").withBody(equalTo(String.valueOf(chatId))).build());
    }

    private RequestPatternBuilder refusalNotice() {
        return postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(CHAT_ID))))
                .withRequestBody(matchingJsonPath("$.text", equalTo(new Refused().render(Language.RU))))
                .withRequestBody(matchingJsonPath("$.reply_parameters.message_id",
                        equalTo(String.valueOf(TEXT_MESSAGE_ID))));
    }

    private RequestPatternBuilder failureNotice(final long id) {
        return postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(CHAT_ID))))
                .withRequestBody(matchingJsonPath("$.text",
                        equalTo(new Failed(id, "a text", template()).render(Language.RU))))
                .withRequestBody(matchingJsonPath("$.parse_mode", equalTo(Html.MODE)))
                .withRequestBody(matchingJsonPath("$.reply_parameters.message_id",
                        equalTo(String.valueOf(TEXT_MESSAGE_ID))));
    }

    static byte[] png(final int width, final int height) {
        return ByteBuffer.allocate(33)
                .put(new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A})
                .putInt(13).put("IHDR".getBytes())
                .putInt(width).putInt(height)
                .put(new byte[]{8, 6, 0, 0, 0})
                .putInt(0)
                .array();
    }

    private long createTask(final long chatId) {
        return createTask(chatId, "a text");
    }

    private long createTask(final long chatId, final String text) {
        return QuarkusTransaction.requiringNew().call(() -> {
            final var author = authors.findByTelegramId(TELEGRAM_ID).orElseGet(() -> {
                final var created = new Author(new User(TELEGRAM_ID, null, null, null, null), chatId, 0);
                authors.persist(created);
                return created;
            });
            final var message = new Message(author.getId(), chatId, TEXT_MESSAGE_ID, text, "{}");
            messages.persist(message);
            final var task = new Task(message, TEMPLATE);
            tasks.persist(task);
            return task.getId();
        });
    }
}
