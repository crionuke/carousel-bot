package carouselbot.task;

import carouselbot.BotApiMock;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.telegram.User;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class TaskApiTest {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G'};
    static final long TELEGRAM_ID = 900;

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Inject
    TaskRepository tasks;

    @BeforeEach
    void removeTasks() {
        QuarkusTransaction.requiringNew().run(() -> tasks.deleteAll());
    }

    @Test
    void handsOutNothingWhileNoTaskWaits() {
        given().get("/tasks").then().statusCode(200).body("size()", is(0));
        given().get("/tasks/next").then().statusCode(204);
    }

    @Test
    void handsOutTheOldestWaitingTaskAndKeepsIt() {
        final var first = createTask("first\nline \"quoted\"");
        final var second = createTask("second");

        given().get("/tasks/next").then().statusCode(200)
                .body("id", is((int) first)).body("status", is("IN_WORK")).body("text", is("first\nline \"quoted\""));
        given().get("/tasks/next").then().statusCode(200).body("id", is((int) first));
        given().get("/tasks").then().statusCode(200).body("size()", is(2))
                .body("[0].id", is((int) first)).body("[0].status", is("IN_WORK")).body("[0].createdAt", notNullValue())
                .body("[1].id", is((int) second)).body("[1].status", is("WAITING")).body("[1].reason", nullValue());
        given().get("/tasks/" + first + "/text").then().statusCode(200)
                .contentType("text/plain").body(is("first\nline \"quoted\""));
    }

    @Test
    void resultMakesTheTaskInWorkDone() {
        final var id = createTask("a text");
        given().get("/tasks/next").then().statusCode(200);

        given().multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);

        given().get("/tasks").then().body("[0].status", is("DONE")).body("[0].reason", nullValue());
        given().get("/tasks/next").then().statusCode(204);
        given().multiPart("slides", "01-title.png", PNG, "image/png").post("/tasks/" + id + "/result")
                .then().statusCode(409);
        given().contentType("application/json").body("{\"reason\":\"late\"}").post("/tasks/" + id + "/failure")
                .then().statusCode(409);
    }

    @Test
    void failureMakesTheTaskInWorkFailedWithTheReason() {
        final var id = createTask("a text");
        given().get("/tasks/next").then().statusCode(200);

        given().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(202);

        given().get("/tasks").then().body("[0].status", is("FAILED")).body("[0].reason", is("no slides drawn"));
        given().get("/tasks/next").then().statusCode(204);
    }

    @Test
    void rejectsAnAnswerToAWaitingTask() {
        final var id = createTask("a text");

        given().multiPart("slides", "01-title.png", PNG, "image/png").post("/tasks/" + id + "/result")
                .then().statusCode(409);
        given().get("/tasks").then().body("[0].status", is("WAITING"));
    }

    @Test
    void rejectsAnUnknownTask() {
        given().get("/tasks/999999/text").then().statusCode(404);
        given().multiPart("slides", "01-title.png", PNG, "image/png").post("/tasks/999999/result")
                .then().statusCode(404);
        given().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post("/tasks/999999/failure")
                .then().statusCode(404);
    }

    @Test
    void rejectsFailureWithoutReason() {
        final var id = createTask("a text");
        given().get("/tasks/next").then().statusCode(200);

        given().contentType("application/json").body("{\"reason\":\"\"}")
                .post("/tasks/" + id + "/failure")
                .then().statusCode(400);
    }

    private long createTask(final String text) {
        return QuarkusTransaction.requiringNew().call(() -> {
            final var author = authors.findByTelegramId(TELEGRAM_ID).orElseGet(() -> {
                final var created = new Author(new User(TELEGRAM_ID, null, null, null, null), TELEGRAM_ID);
                authors.persist(created);
                return created;
            });
            final var message = new Message(author.getId(), TELEGRAM_ID, 1L, text, "{}");
            messages.persist(message);
            final var task = new Task(message);
            tasks.persist(task);
            return task.getId();
        });
    }
}
