package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record InlineKeyboardButton(String text, @JsonProperty("callback_data") String callbackData, String url) {

    public InlineKeyboardButton(final String text, final String callbackData) {
        this(text, callbackData, null);
    }

    public static InlineKeyboardButton link(final String text, final String url) {
        return new InlineKeyboardButton(text, null, url);
    }
}
