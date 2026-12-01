package carouselbot;

import carouselbot.worker.WorkerTokenFilter;
import io.restassured.specification.RequestSpecification;
import jakarta.ws.rs.core.HttpHeaders;
import org.eclipse.microprofile.config.ConfigProvider;

import static io.restassured.RestAssured.given;

public final class WorkerApi {

    private WorkerApi() {
    }

    public static RequestSpecification worker() {
        return given().header(HttpHeaders.AUTHORIZATION, WorkerTokenFilter.SCHEME + " " + token());
    }

    public static String token() {
        return ConfigProvider.getConfig().getValue("worker.token", String.class);
    }
}
