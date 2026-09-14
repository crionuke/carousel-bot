package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EditMessageTextRequest(@JsonProperty("chat_id") long chatId,
                                     @JsonProperty("message_id") long messageId, String text,
                                     @JsonProperty("parse_mode") String parseMode,
                                     @JsonProperty("link_preview_options") LinkPreviewOptions linkPreviewOptions,
                                     @JsonProperty("reply_markup") InlineKeyboardMarkup replyMarkup) {

    public static EditMessageTextRequest html(final long chatId, final long messageId, final String text,
                                              final InlineKeyboardButton button) {
        return new EditMessageTextRequest(chatId, messageId, text, Html.MODE, LinkPreviewOptions.DISABLED,
                InlineKeyboardMarkup.of(button));
    }
}
