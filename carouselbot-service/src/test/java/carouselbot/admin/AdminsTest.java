package carouselbot.admin;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminsTest {

    static final long ADMIN = 11;
    static final long AUTHOR = 12;

    @Test
    void includesNobodyWhileTheIdsAreUnset() {
        assertFalse(admins(Optional.empty()).includes(ADMIN));
    }

    @Test
    void includesAListedId() {
        assertTrue(admins(Optional.of(List.of(ADMIN))).includes(ADMIN));
    }

    @Test
    void leavesOutAnIdItWasNotTold() {
        assertFalse(admins(Optional.of(List.of(ADMIN))).includes(AUTHOR));
    }

    private static Admins admins(final Optional<List<Long>> telegramIds) {
        return new Admins(() -> telegramIds);
    }
}
