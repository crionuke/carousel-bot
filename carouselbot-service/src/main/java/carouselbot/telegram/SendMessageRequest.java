package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SendMessageRequest(@JsonProperty("chat_id") long chatId, String text) {
}
