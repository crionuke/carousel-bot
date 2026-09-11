package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EditMessageTextRequest(@JsonProperty("chat_id") long chatId,
                                     @JsonProperty("message_id") long messageId, String text,
                                     @JsonProperty("reply_markup") InlineKeyboardMarkup replyMarkup) {

    public static EditMessageTextRequest withButton(final long chatId, final long messageId, final String text,
                                                    final InlineKeyboardButton button) {
        return new EditMessageTextRequest(chatId, messageId, text, InlineKeyboardMarkup.of(button));
    }
}
