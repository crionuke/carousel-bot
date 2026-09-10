package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReplyParameters(@JsonProperty("message_id") long messageId) {
}
