package carouselbot.log;

import jakarta.ws.rs.container.ContainerRequestContext;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TraceFilterTest {

    final TraceFilter filter;

    TraceFilterTest() {
        filter = new TraceFilter();
    }

    @Test
    void takesTraceIdFromRequestHeaderAndClearsItAfterResponse() {
        final var request = request("req-9");
        filter.filter(request);
        assertEquals("req-9", MDC.get(Trace.TRACE_ID));
        filter.filter(request, null);
        assertNull(MDC.get(Trace.TRACE_ID));
    }

    @Test
    void generatesTraceIdWithoutHeader() {
        final var request = request(null);
        filter.filter(request);
        assertNotNull(MDC.get(Trace.TRACE_ID));
        filter.filter(request, null);
    }

    private static ContainerRequestContext request(final String requestId) {
        return (ContainerRequestContext) Proxy.newProxyInstance(ContainerRequestContext.class.getClassLoader(),
                new Class<?>[]{ContainerRequestContext.class},
                (proxy, method, args) -> method.getName().equals("getHeaderString")
                        && TraceFilter.REQUEST_ID_HEADER.equals(args[0]) ? requestId : null);
    }
}
