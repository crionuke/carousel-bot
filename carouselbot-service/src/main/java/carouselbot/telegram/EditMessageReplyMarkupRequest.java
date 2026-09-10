package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EditMessageReplyMarkupRequest(@JsonProperty("chat_id") long chatId,
                                            @JsonProperty("message_id") long messageId) {
}
