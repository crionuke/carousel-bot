package carouselbot.task;

public class ResultRejectedException extends RuntimeException {

    public ResultRejectedException(final String reason) {
        super(reason);
    }
}
