package carouselbot.log;

import org.slf4j.MDC;

import java.util.UUID;

public final class Trace implements AutoCloseable {

    public static final String TRACE_ID = "traceId";
    public static final String TELEGRAM_ID = "telegramId";

    private Trace() {
    }

    public static Trace start() {
        return start(UUID.randomUUID().toString());
    }

    public static Trace start(final String traceId) {
        MDC.put(TRACE_ID, traceId);
        return new Trace();
    }

    public static Trace start(final long telegramId) {
        final var trace = start();
        telegramId(telegramId);
        return trace;
    }

    public static void telegramId(final long telegramId) {
        MDC.put(TELEGRAM_ID, Long.toString(telegramId));
    }

    @Override
    public void close() {
        MDC.clear();
    }
}
