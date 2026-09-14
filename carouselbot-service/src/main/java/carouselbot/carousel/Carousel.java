package carouselbot.carousel;

import carouselbot.slide.SlideSpec;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

final class Carousel {

    static final int MIN_SLIDES = 2;
    static final int MAX_SLIDES = 10;
    static final int WIDTH = 1080;
    static final int HEIGHT = 1350;
    static final Pattern NAME = Pattern.compile("\\d{2}-[a-z0-9]+(-[a-z0-9]+)*\\.png");

    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] IHDR = {'I', 'H', 'D', 'R'};
    private static final int IHDR_OFFSET = 12;
    private static final int SIZE_OFFSET = 16;
    private static final int HEADER_LENGTH = 24;

    private Carousel() {
    }

    static void require(final List<SlideSpec> slides) {
        if (slides.size() < MIN_SLIDES || slides.size() > MAX_SLIDES) {
            throw new ResultRejectedException(
                    "%d slides, not %d to %d".formatted(slides.size(), MIN_SLIDES, MAX_SLIDES));
        }
        slides.forEach(Carousel::requireSlide);
        final var orders = slides.stream().map(slide -> slide.name().substring(0, 2)).sorted().toList();
        final var expected = IntStream.rangeClosed(1, slides.size()).mapToObj("%02d"::formatted).toList();
        if (!orders.equals(expected)) {
            throw new ResultRejectedException("slides are %s, not %s to %s".formatted(
                    String.join(", ", orders), expected.getFirst(), expected.getLast()));
        }
    }

    private static void requireSlide(final SlideSpec slide) {
        if (!NAME.matcher(slide.name()).matches()) {
            throw new ResultRejectedException("slide %s is not named NN-what.png".formatted(slide.name()));
        }
        final var content = slide.content();
        if (content.length < HEADER_LENGTH
                || !Arrays.equals(content, 0, PNG_SIGNATURE.length, PNG_SIGNATURE, 0, PNG_SIGNATURE.length)
                || !Arrays.equals(content, IHDR_OFFSET, IHDR_OFFSET + IHDR.length, IHDR, 0, IHDR.length)) {
            throw new ResultRejectedException("slide %s is not a PNG".formatted(slide.name()));
        }
        final var size = ByteBuffer.wrap(content, SIZE_OFFSET, 8);
        final var width = size.getInt();
        final var height = size.getInt();
        if (width != WIDTH || height != HEIGHT) {
            throw new ResultRejectedException("slide %s is %d×%d, not %d×%d".formatted(
                    slide.name(), width, height, WIDTH, HEIGHT));
        }
    }
}
