package carouselbot.task;

import carouselbot.BotApiMock;
import carouselbot.WorkerApi;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.card.Failed;
import carouselbot.card.Language;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.slide.SlideRepository;
import carouselbot.template.Template;
import carouselbot.template.TemplateService;
import carouselbot.telegram.Html;
import carouselbot.telegram.User;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.HttpHeaders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import static carouselbot.WorkerApi.worker;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class TaskApiTest {

    static final byte[] PNG = png(1080, 1350);
    static final long TELEGRAM_ID = 900;
    static final String BOUNDARY = "----carouselbot";
    static final int TAR_BLOCK = 512;
    static final int TAR_SIZE_AT = 124;
    static final int TAR_SIZE_LENGTH = 12;
    static final String TEMPLATE = "light";

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Inject
    TaskRepository tasks;

    @Inject
    SlideRepository slides;

    @Inject
    TaskService taskService;

    @Inject
    TemplateService templates;

    @BeforeEach
    void removeTasks() {
        QuarkusTransaction.requiringNew().run(() -> {
            slides.deleteAll();
            tasks.deleteAll();
        });
    }

    @Test
    void rejectsEveryEndpointWithoutAWorkerToken() {
        final var id = createTask("a text");

        rejectsUnauthorized(() -> given(), id);

        worker().get("/tasks").then().statusCode(200).body("[0].status", is("WAITING"));
    }

    @Test
    void rejectsEveryEndpointWithAWrongWorkerToken() {
        final var id = createTask("a text");

        rejectsUnauthorized(() -> given().header(HttpHeaders.AUTHORIZATION, "Bearer wrong-token"), id);
        rejectsUnauthorized(() -> given().header(HttpHeaders.AUTHORIZATION, WorkerApi.token()), id);

        worker().get("/tasks").then().statusCode(200).body("[0].status", is("WAITING"));
    }

    @Test
    void handsOutATaskForTheWorkerToken() {
        final var id = createTask("a text");

        worker().get("/tasks/next").then().statusCode(200).body("id", is((int) id));
    }

    @Test
    void acceptsTheBearerSchemeInAnyCase() {
        final var id = createTask("a text");

        given().header(HttpHeaders.AUTHORIZATION, "bearer  " + WorkerApi.token())
                .get("/tasks/next").then().statusCode(200).body("id", is((int) id));
    }

    @Test
    void leavesThePublicPagesOpen() {
        given().get("/").then().statusCode(200);
        given().get("/c/deadbeef").then().statusCode(404);
    }

    @Test
    void handsOutNothingWhileNoTaskWaits() {
        worker().get("/tasks").then().statusCode(200).body("size()", is(0));
        worker().get("/tasks/next").then().statusCode(204);
    }

    @Test
    void handsOutTheOldestWaitingTask() {
        final var first = createTask("first\nline \"quoted\"");
        final var second = createTask("second");

        worker().get("/tasks/next").then().statusCode(200)
                .body("id", is((int) first)).body("status", is("IN_WORK"))
                .body("templateKey", is(TEMPLATE)).body("text", nullValue());
        worker().get("/tasks").then().statusCode(200).body("size()", is(2))
                .body("[0].id", is((int) first)).body("[0].status", is("IN_WORK")).body("[0].createdAt", notNullValue())
                .body("[0].title", is("first line \"quoted\""))
                .body("[1].id", is((int) second)).body("[1].status", is("WAITING")).body("[1].reason", nullValue())
                .body("[0].slides", empty());
        worker().get("/tasks/" + first + "/text").then().statusCode(200)
                .contentType("text/plain").body(is("first\nline \"quoted\""));
    }

    @Test
    void nextFailsTheTaskInWorkAndReportsIt() {
        final var first = createTask("first");
        final var second = createTask("second");
        worker().get("/tasks/next").then().statusCode(200).body("id", is((int) first));
        final var balance = balanceOfAuthor();

        worker().get("/tasks/next").then().statusCode(200).body("id", is((int) second));

        worker().get("/tasks").then().statusCode(200)
                .body("[0].status", is("FAILED")).body("[0].reason", is(TaskService.ABANDONED))
                .body("[1].status", is("IN_WORK"));
        assertEquals(balance + 1, balanceOfAuthor());
        BotApiMock.server.verify(1, failureNotice(first, "first"));
    }

    @Test
    void nextFailsTheTaskInWorkEvenWhenNothingWaits() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().get("/tasks/next").then().statusCode(204);

        worker().get("/tasks").then().body("[0].status", is("FAILED")).body("[0].reason", is(TaskService.ABANDONED));
        BotApiMock.server.verify(1, failureNotice(id));
    }

    @Test
    void countsNothingAheadOfTheOnlyTask() {
        final var only = createTask("a text");

        assertEquals(0, taskService.countAhead(only));
    }

    @Test
    void countsTheTaskInWorkAndTheOlderWaitingAheadButNeverTheTaskItself() {
        final var first = createTask("first");
        final var second = createTask("second");
        final var third = createTask("third");
        worker().get("/tasks/next").then().statusCode(200).body("id", is((int) first));

        assertEquals(0, taskService.countAhead(first));
        assertEquals(1, taskService.countAhead(second));
        assertEquals(2, taskService.countAhead(third));
    }

    @Test
    void handsOutTheTemplateOfTheTaskAsATar() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        final var archive = worker().get("/tasks/" + id + "/template").then().statusCode(200)
                .contentType(TaskResource.TAR).extract().asByteArray();

        final var files = unpack(archive);
        assertEquals(List.of("TEMPLATE.md", "index.html"), List.copyOf(files.keySet()));
        assertTrue(new String(files.get("TEMPLATE.md"), StandardCharsets.UTF_8).contains("title: Светлая"));
        assertEquals(0, archive.length % TAR_BLOCK);
    }

    @Test
    void templateThatIsGoneFailsTheTaskAndRefundsTheBalance() {
        final var id = createTask("a text", "vanished");
        final var balance = balanceOfAuthor();
        worker().get("/tasks/next").then().statusCode(200).body("templateKey", is("vanished"));

        worker().get("/tasks/" + id + "/template").then().statusCode(404);

        worker().get("/tasks").then().body("[0].status", is("FAILED"))
                .body("[0].reason", is(TaskResource.TEMPLATE_GONE.formatted("vanished")));
        worker().get("/tasks/next").then().statusCode(204);
        assertEquals(balance + 1, balanceOfAuthor());
    }

    @Test
    void rejectsTheTemplateOfAnUnknownTask() {
        worker().get("/tasks/999999/template").then().statusCode(404);
    }

    @Test
    void resultMakesTheTaskInWorkDoneAndKeepsTheSlides() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("title", "a worker title")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .multiPart("slides", "01-title.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("DONE")).body("[0].reason", nullValue())
                .body("[0].title", is("a worker title")).body("[0].usage", nullValue())
                .body("[0].slides", contains("01-title.png", "02-text.png"));
        final var stored = QuarkusTransaction.requiringNew().call(() -> slides.findByTaskIdOrderByName(id));
        assertEquals(2, stored.size());
        assertEquals("01-title.png", stored.getFirst().getName());
        assertArrayEquals(PNG, stored.getFirst().getContent());
        worker().get("/tasks/next").then().statusCode(204);
        worker().multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(409);
        worker().contentType("application/json").body("{\"reason\":\"late\"}").post("/tasks/" + id + "/failure")
                .then().statusCode(409);
    }

    @Test
    void titleOfAResultIsReadAsUtf8() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().contentType("multipart/form-data; boundary=" + BOUNDARY).body(resultBody("Пять привычек"))
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].title", is("Пять привычек"));
    }

    @Test
    void resultKeepsWhatBothRunsSpent() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("title", "a worker title").multiPart("costUsd", "0.038245")
                .multiPart("inputTokens", "19").multiPart("outputTokens", "481")
                .multiPart("cacheReadTokens", "31219").multiPart("model", "claude-haiku-4-5-20251001")
                .multiPart("durationMs", "6237")
                .multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("DONE"))
                .body("[0].usage.costUsd", is(0.038245f)).body("[0].usage.inputTokens", is(19))
                .body("[0].usage.outputTokens", is(481)).body("[0].usage.cacheReadTokens", is(31219))
                .body("[0].usage.model", is("claude-haiku-4-5-20251001")).body("[0].usage.durationMs", is(6237));
    }

    @Test
    void aRejectedResultKeepsWhatItSpent() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("costUsd", "0.5").multiPart("model", "claude-sonnet-4-5")
                .multiPart("slides", "01-title.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(400);

        worker().get("/tasks").then().body("[0].status", is("FAILED"))
                .body("[0].usage.costUsd", is(0.5f)).body("[0].usage.model", is("claude-sonnet-4-5"))
                .body("[0].usage.inputTokens", nullValue());
    }

    @Test
    void failureKeepsWhatItSpent() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().contentType("application/json")
                .body("{\"reason\":\"no slides drawn\",\"costUsd\":0.25,\"inputTokens\":19,"
                        + "\"outputTokens\":481,\"cacheReadTokens\":31219,\"model\":\"claude-sonnet-4-5\","
                        + "\"durationMs\":6237}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("FAILED"))
                .body("[0].usage.costUsd", is(0.25f)).body("[0].usage.inputTokens", is(19))
                .body("[0].usage.outputTokens", is(481)).body("[0].usage.cacheReadTokens", is(31219))
                .body("[0].usage.model", is("claude-sonnet-4-5")).body("[0].usage.durationMs", is(6237));
    }

    @Test
    void resultWithOneSlideFailsTheTask() {
        rejects("1 slides, not 2 to 10",
                worker().multiPart("slides", "01-title.png", PNG, "image/png"));
    }

    @Test
    void resultWithElevenSlidesFailsTheTask() {
        var request = worker();
        for (var order = 1; order <= 11; order++) {
            request = request.multiPart("slides", "%02d-slide.png".formatted(order), PNG, "image/png");
        }
        rejects("11 slides, not 2 to 10", request);
    }

    @Test
    void resultWithASlideOfAnotherSizeFailsTheTask() {
        rejects("slide 02-text.png is 800×600, not 1080×1350",
                worker().multiPart("slides", "01-title.png", PNG, "image/png")
                        .multiPart("slides", "02-text.png", png(800, 600), "image/png"));
    }

    @Test
    void resultWithANonPngSlideFailsTheTask() {
        rejects("slide 02-text.png is not a PNG",
                worker().multiPart("slides", "01-title.png", PNG, "image/png")
                        .multiPart("slides", "02-text.png", "not a png".getBytes(), "image/png"));
    }

    @Test
    void resultWithAMisnamedSlideFailsTheTask() {
        rejects("slide Title.png is not named NN-what.png",
                worker().multiPart("slides", "Title.png", PNG, "image/png")
                        .multiPart("slides", "02-text.png", PNG, "image/png"));
    }

    @Test
    void resultWithADigitInASlideNameMakesTheTaskDone() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("slides", "01-day-13.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("DONE"))
                .body("[0].slides", contains("01-day-13.png", "02-text.png"));
    }

    @Test
    void resultWithSlidesOutOfOrderFailsTheTask() {
        rejects("slides are 01, 03, not 01 to 02",
                worker().multiPart("slides", "01-title.png", PNG, "image/png")
                        .multiPart("slides", "03-text.png", PNG, "image/png"));
    }

    @Test
    void resultWithARepeatedOrderFailsTheTask() {
        rejects("slides are 01, 01, not 01 to 02",
                worker().multiPart("slides", "01-title.png", PNG, "image/png")
                        .multiPart("slides", "01-text.png", PNG, "image/png"));
    }

    private void rejects(final String reason, final RequestSpecification request) {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        request.post("/tasks/" + id + "/result").then().statusCode(400).body("reason", is(reason));

        worker().get("/tasks").then().body("[0].status", is("FAILED")).body("[0].reason", is(reason))
                .body("[0].slides", empty());
        worker().get("/tasks/next").then().statusCode(204);
    }

    @Test
    void failureMakesTheTaskInWorkFailedWithTheReason() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("FAILED")).body("[0].reason", is("no slides drawn"))
                .body("[0].usage", nullValue());
        worker().get("/tasks/next").then().statusCode(204);
    }

    @Test
    void failureKeepsNothingOfThePromptOrTheTemplate() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().contentType("application/json")
                .body("{\"reason\":\"cannot read /home/worker/workspace/.claude/skills/generate-carousel/SKILL.md\"}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("FAILED"))
                .body("[0].reason", is("cannot read /…/workspace/.claude/skills/…"));
    }

    @Test
    void titleKeepsNothingOfTheTemplate() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().multiPart("title", "The set the tests draw with: one kind of Slide")
                .multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("DONE")).body("[0].title", is(Scrub.CUT));
    }

    @Test
    void refusalMakesTheTaskInWorkFailedAndRefundsTheBalance() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);
        final var balance = balanceOfAuthor();

        worker().contentType("application/json").body("{}")
                .post("/tasks/" + id + "/refusal")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("FAILED"))
                .body("[0].reason", is(TaskService.REFUSED)).body("[0].usage", nullValue())
                .body("[0].slides", empty());
        assertEquals(balance + 1, balanceOfAuthor());
        worker().get("/tasks/next").then().statusCode(204);
    }

    @Test
    void refusalKeepsWhatTheScreeningSpent() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().contentType("application/json")
                .body("{\"costUsd\":0.0004,\"inputTokens\":11,\"outputTokens\":3,\"cacheReadTokens\":0,"
                        + "\"model\":\"claude-haiku-4-5-20251001\",\"durationMs\":902}")
                .post("/tasks/" + id + "/refusal")
                .then().statusCode(202);

        worker().get("/tasks").then().body("[0].status", is("FAILED"))
                .body("[0].usage.costUsd", is(0.0004f)).body("[0].usage.inputTokens", is(11))
                .body("[0].usage.outputTokens", is(3)).body("[0].usage.cacheReadTokens", is(0))
                .body("[0].usage.model", is("claude-haiku-4-5-20251001")).body("[0].usage.durationMs", is(902));
    }

    @Test
    void rejectsARefusalOfATaskThatIsNotInWork() {
        final var id = createTask("a text");

        worker().contentType("application/json").body("{}").post("/tasks/" + id + "/refusal")
                .then().statusCode(409);

        worker().get("/tasks").then().body("[0].status", is("WAITING")).body("[0].reason", nullValue());
    }

    @Test
    void rejectsAnAnswerToAWaitingTask() {
        final var id = createTask("a text");

        worker().multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(409);
        worker().multiPart("slides", "01-title.png", PNG, "image/png").post("/tasks/" + id + "/result")
                .then().statusCode(409);
        worker().get("/tasks").then().body("[0].status", is("WAITING")).body("[0].reason", nullValue());
    }

    @Test
    void rejectsAnUnknownTask() {
        worker().get("/tasks/999999/text").then().statusCode(404);
        worker().multiPart("slides", "01-title.png", PNG, "image/png").post("/tasks/999999/result")
                .then().statusCode(404);
        worker().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post("/tasks/999999/failure")
                .then().statusCode(404);
        worker().contentType("application/json").body("{}").post("/tasks/999999/refusal")
                .then().statusCode(404);
    }

    @Test
    void rejectsFailureWithoutReason() {
        final var id = createTask("a text");
        worker().get("/tasks/next").then().statusCode(200);

        worker().contentType("application/json").body("{\"reason\":\"\"}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(400);
    }

    private static void rejectsUnauthorized(final Supplier<RequestSpecification> request, final long id) {
        final var task = "/tasks/" + id;
        request.get().get("/tasks").then().statusCode(401).header(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        request.get().get("/tasks/next").then().statusCode(401);
        request.get().get(task + "/text").then().statusCode(401);
        request.get().get(task + "/template").then().statusCode(401);
        request.get().multiPart("slides", "01-title.png", PNG, "image/png").post(task + "/result")
                .then().statusCode(401);
        request.get().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post(task + "/failure").then().statusCode(401);
        request.get().contentType("application/json").body("{}").post(task + "/refusal").then().statusCode(401);
    }

    static byte[] resultBody(final String title) {
        final var body = new ByteArrayOutputStream();
        append(body, "--%s\r\nContent-Disposition: form-data; name=\"title\"\r\n\r\n%s\r\n".formatted(BOUNDARY, title));
        for (final var name : List.of("01-title.png", "02-text.png")) {
            append(body, ("--%s\r\nContent-Disposition: form-data; name=\"slides\"; filename=\"%s\"\r\n"
                    + "Content-Type: image/png\r\n\r\n").formatted(BOUNDARY, name));
            body.writeBytes(PNG);
            append(body, "\r\n");
        }
        append(body, "--%s--\r\n".formatted(BOUNDARY));
        return body.toByteArray();
    }

    static void append(final ByteArrayOutputStream body, final String part) {
        body.writeBytes(part.getBytes(StandardCharsets.UTF_8));
    }

    static Map<String, byte[]> unpack(final byte[] archive) {
        final var files = new LinkedHashMap<String, byte[]>();
        var at = 0;
        while (at + TAR_BLOCK <= archive.length && archive[at] != 0) {
            final var header = new String(archive, at, TAR_BLOCK, StandardCharsets.UTF_8);
            final var size = Integer.parseInt(
                    header.substring(TAR_SIZE_AT, TAR_SIZE_AT + TAR_SIZE_LENGTH).replace("\0", "").trim(), 8);
            at += TAR_BLOCK;
            files.put(header.substring(0, header.indexOf('\0')), Arrays.copyOfRange(archive, at, at + size));
            at += (size + TAR_BLOCK - 1) / TAR_BLOCK * TAR_BLOCK;
        }
        return files;
    }

    private Optional<String> template() {
        return templates.find(TEMPLATE).map(Template::title);
    }

    private RequestPatternBuilder failureNotice(final long id) {
        return failureNotice(id, "a text");
    }

    private RequestPatternBuilder failureNotice(final long id, final String title) {
        return postRequestedFor(urlPathEqualTo("/sendMessage"))
                .withRequestBody(matchingJsonPath("$.chat_id", equalTo(String.valueOf(TELEGRAM_ID))))
                .withRequestBody(matchingJsonPath("$.text",
                        equalTo(new Failed(id, title, template()).render(Language.RU))))
                .withRequestBody(matchingJsonPath("$.parse_mode", equalTo(Html.MODE)))
                .withRequestBody(matchingJsonPath("$.reply_parameters.message_id", equalTo("1")));
    }

    private int balanceOfAuthor() {
        return QuarkusTransaction.requiringNew().call(() -> authors.findByTelegramId(TELEGRAM_ID).orElseThrow())
                .getBalance();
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

    private long createTask(final String text) {
        return createTask(text, TEMPLATE);
    }

    private long createTask(final String text, final String templateKey) {
        return QuarkusTransaction.requiringNew().call(() -> {
            final var author = authors.findByTelegramId(TELEGRAM_ID).orElseGet(() -> {
                final var created = new Author(new User(TELEGRAM_ID, null, null, null, null), TELEGRAM_ID, 0);
                authors.persist(created);
                return created;
            });
            final var message = new Message(author.getId(), TELEGRAM_ID, 1L, text, "{}");
            messages.persist(message);
            final var task = new Task(message, templateKey);
            tasks.persist(task);
            return task.getId();
        });
    }
}
