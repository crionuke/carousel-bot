package carouselbot.site;

import carouselbot.BotApiMock;
import carouselbot.author.Author;
import carouselbot.author.AuthorRepository;
import carouselbot.message.Message;
import carouselbot.message.MessageRepository;
import carouselbot.task.Task;
import carouselbot.task.TaskRepository;
import carouselbot.telegram.User;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicLong;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class CarouselPageTest {

    static final byte[] PNG = png();
    static final long TELEGRAM_ID = 960;
    static final long CHAT_ID = 961;
    static final String TEMPLATE = "basic";
    static final String TEXT = "a text nobody outside the chat may read";
    static final String COVER = "01-title.png";
    static final String SECOND = "02-text.png";
    static final String FOREIGN = "01-cover.png";

    static final AtomicLong telegramMessageIds = new AtomicLong(7000);

    @Inject
    AuthorRepository authors;

    @Inject
    MessageRepository messages;

    @Inject
    TaskRepository tasks;

    @Test
    void servesTheSlidesOfTheToken() {
        final var id = publish(COVER, SECOND);
        final var token = token(id);

        given().get("/c/" + token)
                .then()
                .statusCode(200)
                .contentType(containsString("text/html"))
                .body(containsString("<meta name=\"robots\" content=\"noindex\">"))
                .body(containsString(CarouselView.HEADING.formatted(id)))
                .body(containsString("/c/%s/slides/%s".formatted(token, COVER)))
                .body(containsString("/c/%s/slides/%s".formatted(token, SECOND)));
    }

    @Test
    void keepsTheTextOffThePage() {
        final var id = publish(COVER, SECOND);

        given().get("/c/" + token(id))
                .then()
                .statusCode(200)
                .body(not(containsString(TEXT)));
    }

    @Test
    void servesASlideAsPng() {
        final var id = publish(COVER, SECOND);

        final var served = given().get("/c/%s/slides/%s".formatted(token(id), COVER))
                .then()
                .statusCode(200)
                .contentType(containsString("image/png"))
                .header("Cache-Control", containsString("max-age"))
                .extract().asByteArray();

        assertArrayEquals(PNG, served);
    }

    @Test
    void answersNothingToAnUnknownToken() {
        given().get("/c/deadbeef").then().statusCode(404);
        given().get("/c/deadbeef/slides/" + COVER).then().statusCode(404);
    }

    @Test
    void answersNothingToASlideOfAnotherCarousel() {
        final var own = publish(COVER, SECOND);
        final var other = publish(FOREIGN, SECOND);

        given().get("/c/%s/slides/%s".formatted(token(own), FOREIGN)).then().statusCode(404);
        given().get("/c/%s/slides/%s".formatted(token(other), FOREIGN)).then().statusCode(200);
    }

    private long publish(final String cover, final String second) {
        final var id = createTask();
        given().get("/tasks/next").then().statusCode(200);
        given().multiPart("slides", cover, PNG, "image/png")
                .multiPart("slides", second, PNG, "image/png")
                .post("/tasks/" + id + "/result")
                .then().statusCode(202);
        return id;
    }

    private long createTask() {
        return QuarkusTransaction.requiringNew().call(() -> {
            final var author = authors.findByTelegramId(TELEGRAM_ID).orElseGet(() -> {
                final var created = new Author(new User(TELEGRAM_ID, null, null, null, null), CHAT_ID, 0);
                authors.persist(created);
                return created;
            });
            final var message = new Message(author.getId(), CHAT_ID, telegramMessageIds.incrementAndGet(), TEXT, "{}");
            messages.persist(message);
            final var task = new Task(message, TEMPLATE, false);
            tasks.persist(task);
            return task.getId();
        });
    }

    private String token(final long id) {
        return QuarkusTransaction.requiringNew().call(() -> tasks.findById(id).getToken());
    }

    static byte[] png() {
        return ByteBuffer.allocate(33)
                .put(new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A})
                .putInt(13).put("IHDR".getBytes())
                .putInt(1080).putInt(1350)
                .put(new byte[]{8, 6, 0, 0, 0})
                .putInt(0)
                .array();
    }
}
