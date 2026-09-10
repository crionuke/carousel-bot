package carouselbot.log;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.MDC;

@Provider
public class TraceFilter implements ContainerRequestFilter, ContainerResponseFilter {

    static final String REQUEST_ID_HEADER = "X-Request-ID";

    @Override
    public void filter(final ContainerRequestContext request) {
        final var requestId = request.getHeaderString(REQUEST_ID_HEADER);
        if (requestId != null) {
            Trace.start(requestId);
        } else {
            Trace.start();
        }
    }

    @Override
    public void filter(final ContainerRequestContext request, final ContainerResponseContext response) {
        MDC.clear();
    }
}
