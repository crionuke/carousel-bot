package carouselbot.worker;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@WorkerOnly
@Provider
@ApplicationScoped
@Priority(WorkerTokenFilter.AFTER_TRACE)
@AllArgsConstructor
@Slf4j
public class WorkerTokenFilter implements ContainerRequestFilter {

    static final int AFTER_TRACE = Priorities.USER + 1;
    public static final String SCHEME = "Bearer";

    private final WorkerConfig config;

    @Override
    public void filter(final ContainerRequestContext request) {
        final var header = request.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (header == null) {
            reject(request, "no worker token");
        } else if (!MessageDigest.isEqual(bytes(bearerToken(header)), bytes(config.token()))) {
            reject(request, "wrong worker token");
        }
    }

    private static String bearerToken(final String header) {
        final var parts = header.strip().split("\\s+", 2);
        return parts.length == 2 && parts[0].equalsIgnoreCase(SCHEME) ? parts[1] : "";
    }

    private static void reject(final ContainerRequestContext request, final String why) {
        log.warn("Request rejected: {} {} with {}", request.getMethod(), request.getUriInfo().getPath(), why);
        request.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, SCHEME)
                .build());
    }

    private static byte[] bytes(final String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }
}
