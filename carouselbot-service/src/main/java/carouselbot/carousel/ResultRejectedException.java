package carouselbot.carousel;

class ResultRejectedException extends RuntimeException {

    ResultRejectedException(final String reason) {
        super(reason);
    }
}
