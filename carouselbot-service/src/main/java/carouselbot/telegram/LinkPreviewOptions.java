package carouselbot.telegram;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LinkPreviewOptions(@JsonProperty("is_disabled") boolean isDisabled) {

    public static final LinkPreviewOptions DISABLED = new LinkPreviewOptions(true);
}
