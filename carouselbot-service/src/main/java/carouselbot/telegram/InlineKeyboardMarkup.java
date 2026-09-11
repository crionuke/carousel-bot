package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.stream.IntStream;

public record InlineKeyboardMarkup(@JsonProperty("inline_keyboard") List<List<InlineKeyboardButton>> inlineKeyboard) {

    private static final int BUTTONS_IN_ROW = 3;

    public static InlineKeyboardMarkup of(final InlineKeyboardButton button) {
        return of(List.of(button));
    }

    public static InlineKeyboardMarkup of(final List<InlineKeyboardButton> buttons) {
        return new InlineKeyboardMarkup(
                IntStream.iterate(0, from -> from < buttons.size(), from -> from + BUTTONS_IN_ROW)
                        .mapToObj(from -> buttons.subList(from, Math.min(from + BUTTONS_IN_ROW, buttons.size())))
                        .toList());
    }
}
