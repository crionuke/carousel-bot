package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SendMessageRequest(@JsonProperty("chat_id") long chatId, String text,
                                 @JsonProperty("parse_mode") String parseMode,
                                 @JsonProperty("link_preview_options") LinkPreviewOptions linkPreviewOptions,
                                 @JsonProperty("reply_parameters") ReplyParameters replyParameters,
                                 @JsonProperty("reply_markup") InlineKeyboardMarkup replyMarkup) {

    public static SendMessageRequest of(final long chatId, final String text) {
        return of(chatId, text, null, null);
    }

    public static SendMessageRequest of(final long chatId, final String text, final InlineKeyboardButton button) {
        return of(chatId, text, null, InlineKeyboardMarkup.of(button));
    }

    public static SendMessageRequest reply(final long chatId, final long messageId, final String text) {
        return of(chatId, text, new ReplyParameters(messageId), null);
    }

    public static SendMessageRequest reply(final long chatId, final long messageId, final String text,
                                           final InlineKeyboardButton button) {
        return of(chatId, text, new ReplyParameters(messageId), InlineKeyboardMarkup.of(button));
    }

    public static SendMessageRequest reply(final long chatId, final long messageId, final String text,
                                           final List<InlineKeyboardButton> buttons) {
        return of(chatId, text, new ReplyParameters(messageId), InlineKeyboardMarkup.of(buttons));
    }

    private static SendMessageRequest of(final long chatId, final String text, final ReplyParameters reply,
                                         final InlineKeyboardMarkup markup) {
        return new SendMessageRequest(chatId, text, Html.MODE, LinkPreviewOptions.DISABLED, reply, markup);
    }
}
