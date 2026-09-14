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

    public SendMessageRequest(final long chatId, final String text) {
        this(chatId, text, null, null, null, null);
    }

    public static SendMessageRequest reply(final long chatId, final long messageId, final String text) {
        return new SendMessageRequest(chatId, text, null, null, new ReplyParameters(messageId), null);
    }

    public static SendMessageRequest reply(final long chatId, final long messageId, final String text,
                                           final List<InlineKeyboardButton> buttons) {
        return new SendMessageRequest(chatId, text, null, null, new ReplyParameters(messageId),
                InlineKeyboardMarkup.of(buttons));
    }

    public static SendMessageRequest html(final long chatId, final String text, final InlineKeyboardButton button) {
        return new SendMessageRequest(chatId, text, Html.MODE, LinkPreviewOptions.DISABLED, null,
                InlineKeyboardMarkup.of(button));
    }

    public static SendMessageRequest htmlReply(final long chatId, final long messageId, final String text,
                                               final InlineKeyboardButton button) {
        return new SendMessageRequest(chatId, text, Html.MODE, LinkPreviewOptions.DISABLED,
                new ReplyParameters(messageId), InlineKeyboardMarkup.of(button));
    }
}
