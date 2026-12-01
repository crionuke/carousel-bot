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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.ZipInputStream;

import static carouselbot.WorkerApi.worker;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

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
    static final String TITLE = "Как мы удвоили выручку";
    static final String LABELLED = "<span>%s</span>";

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
                .body(containsString(SlideView.URL.formatted(token, COVER)))
                .body(containsString(SlideView.URL.formatted(token, SECOND)));
    }

    @Test
    void namesTheCarouselByTheTitleTheWorkerWrote() {
        final var id = publish(COVER, SECOND, TITLE);

        given().get("/c/" + token(id))
                .then()
                .statusCode(200)
                .body(containsString(TITLE))
                .body(containsString(CarouselView.NUMBER.formatted(id)));
    }

    @Test
    void namesAnUntitledCarouselByItsNumberAlone() {
        final var id = publish(COVER, SECOND);

        given().get("/c/" + token(id))
                .then()
                .statusCode(200)
                .body(containsString(CarouselView.HEADING.formatted(id)));
    }

    // Also the guard on the title: Task.getTitle falls back to the head of the Text, and a Page
    // that took that fallback would leak the Text on every Carousel the Worker left unnamed.
    @Test
    void keepsTheTextOffThePage() {
        final var id = publish(COVER, SECOND);

        given().get("/c/" + token(id))
                .then()
                .statusCode(200)
                .body(not(containsString(TEXT)));
    }

    @Test
    void offersEverySlideAndTheWholeCarousel() {
        final var id = publish(COVER, SECOND);
        final var token = token(id);

        given().get("/c/" + token)
                .then()
                .statusCode(200)
                .body(containsString(SlideView.DOWNLOAD))
                .body(containsString(SlideView.LABEL.formatted(1)))
                .body(containsString(SlideView.LABEL.formatted(2)))
                .body(containsString(SlideView.DOWNLOAD_URL.formatted(token, COVER)))
                .body(containsString(SlideView.DOWNLOAD_URL.formatted(token, SECOND)))
                .body(containsString(CarouselView.DOWNLOAD_ALL))
                .body(containsString(CarouselView.ARCHIVE_URL.formatted(token)))
                .body(containsString(CarouselView.PREVIOUS))
                .body(containsString(CarouselView.NEXT));
    }

    @Test
    void offersTheShareLinkBesideTheDownload() {
        final var id = publish(COVER, SECOND);
        final var token = token(id);

        given().get("/c/" + token)
                .then()
                .statusCode(200)
                .body(containsString(">" + CarouselView.SHARE + "</a>"))
                .body(containsString("https://t.me/share/url?url=https%3A%2F%2Ft.me%2F" + BotApiMock.BOT_USERNAME
                        + "%3Fstart%3D" + token));
    }

    @Test
    void offersTheGalleryBesideTheDownload() {
        final var id = publish(COVER, SECOND);

        given().get("/c/" + token(id))
                .then()
                .statusCode(200)
                // `Сохранить` opens `Сохранить все` as well: without the whole span either would pass on the other.
                .body(containsString(LABELLED.formatted(SlideView.SAVE)))
                .body(containsString(LABELLED.formatted(CarouselView.SAVE_ALL)))
                .body(containsString(CarouselView.SAVING))
                .body(containsString(CarouselView.FAILED))
                .body(containsString(Download.SLIDE.formatted(id, COVER)))
                .body(containsString(Download.SLIDE.formatted(id, SECOND)));
    }

    @Test
    void servesASlideAsPng() {
        final var id = publish(COVER, SECOND);

        final var served = given().get(SlideView.URL.formatted(token(id), COVER))
                .then()
                .statusCode(200)
                .contentType(containsString("image/png"))
                .header("Cache-Control", containsString("max-age"))
                .extract().asByteArray();

        assertArrayEquals(PNG, served);
    }

    @Test
    void servesASlideAsAFile() {
        final var id = publish(COVER, SECOND);

        final var served = given().get(SlideView.DOWNLOAD_URL.formatted(token(id), COVER))
                .then()
                .statusCode(200)
                .contentType(containsString("image/png"))
                .header("Cache-Control", containsString("max-age"))
                .header("Content-Disposition",
                        CarouselResource.ATTACHMENT.formatted(Download.SLIDE.formatted(id, COVER)))
                .extract().asByteArray();

        assertArrayEquals(PNG, served);
    }

    @Test
    void servesTheCarouselAsAnArchive() throws IOException {
        final var id = publish(COVER, SECOND);

        final var archive = given().get(CarouselView.ARCHIVE_URL.formatted(token(id)))
                .then()
                .statusCode(200)
                .contentType(containsString("application/zip"))
                .header("Content-Disposition",
                        CarouselResource.ATTACHMENT.formatted(Download.ARCHIVE.formatted(id)))
                .extract().asByteArray();

        try (var zip = new ZipInputStream(new ByteArrayInputStream(archive))) {
            assertEquals(COVER, zip.getNextEntry().getName());
            assertArrayEquals(PNG, zip.readAllBytes());
            assertEquals(SECOND, zip.getNextEntry().getName());
            assertArrayEquals(PNG, zip.readAllBytes());
            assertNull(zip.getNextEntry());
        }
    }

    @Test
    void keepsTheTextOutOfTheArchive() {
        final var id = publish(COVER, SECOND);

        final var archive = given().get(CarouselView.ARCHIVE_URL.formatted(token(id)))
                .then()
                .statusCode(200)
                .extract().asByteArray();

        assertFalse(new String(archive, StandardCharsets.ISO_8859_1).contains(TEXT));
    }

    @Test
    void answersNothingToAnUnknownToken() {
        given().get("/c/deadbeef").then().statusCode(404);
        given().get(SlideView.URL.formatted("deadbeef", COVER)).then().statusCode(404);
        given().get(SlideView.DOWNLOAD_URL.formatted("deadbeef", COVER)).then().statusCode(404);
        given().get(CarouselView.ARCHIVE_URL.formatted("deadbeef")).then().statusCode(404);
    }

    @Test
    void answersNothingToASlideOfAnotherCarousel() {
        final var own = token(publish(COVER, SECOND));
        final var other = token(publish(FOREIGN, SECOND));

        given().get(SlideView.URL.formatted(own, FOREIGN)).then().statusCode(404);
        given().get(SlideView.URL.formatted(other, FOREIGN)).then().statusCode(200);
        given().get(SlideView.DOWNLOAD_URL.formatted(own, FOREIGN)).then().statusCode(404);
        given().get(SlideView.DOWNLOAD_URL.formatted(other, FOREIGN)).then().statusCode(200);
    }

    private long publish(final String cover, final String second) {
        return publish(cover, second, null);
    }

    private long publish(final String cover, final String second, final String title) {
        final var id = createTask();
        worker().get("/tasks/next").then().statusCode(200);
        final var result = worker().multiPart("slides", cover, PNG, "image/png")
                .multiPart("slides", second, PNG, "image/png");
        if (title != null) {
            // curl in the Worker posts raw UTF-8; say so here or RestAssured encodes Cyrillic away.
            result.multiPart("title", title, "text/plain; charset=UTF-8");
        }
        result.post("/tasks/" + id + "/result").then().statusCode(202);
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
            final var task = new Task(message, TEMPLATE);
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
