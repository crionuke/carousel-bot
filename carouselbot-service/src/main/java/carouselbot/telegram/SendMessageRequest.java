package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SendMessageRequest(@JsonProperty("chat_id") long chatId, String text,
                                 @JsonProperty("reply_parameters") ReplyParameters replyParameters,
                                 @JsonProperty("reply_markup") InlineKeyboardMarkup replyMarkup) {

    public SendMessageRequest(final long chatId, final String text) {
        this(chatId, text, null, null);
    }

    public static SendMessageRequest withButton(final long chatId, final String text,
                                                final InlineKeyboardButton button) {
        return new SendMessageRequest(chatId, text, null, InlineKeyboardMarkup.of(button));
    }

    public static SendMessageRequest reply(final long chatId, final long messageId, final String text) {
        return new SendMessageRequest(chatId, text, new ReplyParameters(messageId), null);
    }

    public static SendMessageRequest reply(final long chatId, final long messageId, final String text,
                                           final InlineKeyboardButton button) {
        return new SendMessageRequest(chatId, text, new ReplyParameters(messageId), InlineKeyboardMarkup.of(button));
    }
}
