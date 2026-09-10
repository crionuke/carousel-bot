package carouselbot.log;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TraceTest {

    @Test
    void startWithTelegramIdFillsBothKeysAndCloseClearsThem() {
        try (var ignored = Trace.start(42)) {
            assertNotNull(MDC.get(Trace.TRACE_ID));
            assertEquals("42", MDC.get(Trace.TELEGRAM_ID));
        }
        assertNull(MDC.get(Trace.TRACE_ID));
        assertNull(MDC.get(Trace.TELEGRAM_ID));
    }

    @Test
    void startWithoutTelegramIdLeavesItEmptyUntilSet() {
        try (var ignored = Trace.start()) {
            assertNull(MDC.get(Trace.TELEGRAM_ID));
            Trace.telegramId(7);
            assertEquals("7", MDC.get(Trace.TELEGRAM_ID));
        }
    }

    @Test
    void startKeepsGivenTraceId() {
        try (var ignored = Trace.start("req-1")) {
            assertEquals("req-1", MDC.get(Trace.TRACE_ID));
        }
    }
}
