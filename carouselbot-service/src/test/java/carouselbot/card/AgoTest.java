package carouselbot.card;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AgoTest {

    @Test
    void underAMinuteIsJustNow() {
        assertEquals("только что", new Ago(Duration.ofSeconds(30)).text(Language.RU));
    }

    @Test
    void underAnHourCountsMinutes() {
        assertEquals("17 мин назад", new Ago(Duration.ofMinutes(17)).text(Language.RU));
    }

    @Test
    void fromAnHourOnCountsHoursAndMinutes() {
        assertEquals("1 ч 5 мин назад", new Ago(Duration.ofMinutes(65)).text(Language.RU));
    }
}
