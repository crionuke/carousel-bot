package carouselbot.card;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CarouselsTest {

    @ParameterizedTest
    @CsvSource({"1, карусель", "2, карусели", "4, карусели", "5, каруселей", "11, каруселей", "14, каруселей",
            "21, карусель", "111, каруселей", "0, каруселей"})
    void declinesByTheCount(final int count, final String word) {
        assertEquals(word, new Carousels(count).text(Language.RU));
    }
}
