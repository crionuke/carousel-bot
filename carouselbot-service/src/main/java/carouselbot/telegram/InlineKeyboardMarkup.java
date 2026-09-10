package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record InlineKeyboardMarkup(@JsonProperty("inline_keyboard") List<List<InlineKeyboardButton>> inlineKeyboard) {

    public static InlineKeyboardMarkup of(final InlineKeyboardButton button) {
        return new InlineKeyboardMarkup(List.of(List.of(button)));
    }
}
