package carouselbot.task;

import carouselbot.BotApiMock;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
@QuarkusTestResource(BotApiMock.class)
class TaskApiTest {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G'};

    @Test
    void listsNoTasksYet() {
        given().get("/tasks").then().statusCode(200).body("size()", is(0));
    }

    @Test
    void handsOutNothingWhileNoTaskWaits() {
        given().get("/tasks/next").then().statusCode(204);
    }

    @Test
    void acceptsSlidesAsResult() {
        given().multiPart("slides", "01-title.png", PNG, "image/png")
                .multiPart("slides", "02-text.png", PNG, "image/png")
                .post("/tasks/1/result")
                .then().statusCode(202);
    }

    @Test
    void acceptsFailureWithReason() {
        given().contentType("application/json").body("{\"reason\":\"no slides drawn\"}")
                .post("/tasks/1/failure")
                .then().statusCode(202);
    }

    @Test
    void rejectsFailureWithoutReason() {
        given().contentType("application/json").body("{\"reason\":\"\"}")
                .post("/tasks/1/failure")
                .then().statusCode(400);
    }
}
