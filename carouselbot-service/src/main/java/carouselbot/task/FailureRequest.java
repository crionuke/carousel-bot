package carouselbot.task;

import jakarta.validation.constraints.NotBlank;

public record FailureRequest(@NotBlank String reason) {
}
