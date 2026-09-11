package carouselbot.template;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** The ustar archive of a directory, uncompressed, every file a regular entry named by its path under the root. */
final class Tar {

    private static final int BLOCK = 512;
    private static final int NAME_LENGTH = 100;
    private static final int MODE = 100;
    private static final int UID = 108;
    private static final int GID = 116;
    private static final int SIZE = 124;
    private static final int MTIME = 136;
    private static final int CHECKSUM = 148;
    private static final int CHECKSUM_LENGTH = 8;
    private static final int TYPE = 156;
    private static final int MAGIC = 257;
    private static final int VERSION = 263;
    private static final int TRAILING_BLOCKS = 2;

    private Tar() {
    }

    static byte[] of(final Path directory) {
        final var archive = new ByteArrayOutputStream();
        try (var files = Files.walk(directory)) {
            for (final var file : files.filter(Files::isRegularFile).sorted().toList()) {
                append(archive, directory.relativize(file).toString(), Files.readAllBytes(file));
            }
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        archive.writeBytes(new byte[TRAILING_BLOCKS * BLOCK]);
        return archive.toByteArray();
    }

    private static void append(final ByteArrayOutputStream archive, final String name, final byte[] content) {
        final var header = new byte[BLOCK];
        final var path = name.getBytes(StandardCharsets.UTF_8);
        if (path.length > NAME_LENGTH) {
            throw new IllegalStateException("%s does not fit a tar name".formatted(name));
        }
        System.arraycopy(path, 0, header, 0, path.length);
        put(header, MODE, "0000644\0");
        put(header, UID, "0000000\0");
        put(header, GID, "0000000\0");
        put(header, SIZE, "%011o\0".formatted(content.length));
        put(header, MTIME, "00000000000\0");
        header[TYPE] = '0';
        put(header, MAGIC, "ustar");
        put(header, VERSION, "00");
        Arrays.fill(header, CHECKSUM, CHECKSUM + CHECKSUM_LENGTH, (byte) ' ');
        put(header, CHECKSUM, "%06o\0 ".formatted(sum(header)));
        archive.writeBytes(header);
        archive.writeBytes(content);
        archive.writeBytes(new byte[(BLOCK - content.length % BLOCK) % BLOCK]);
    }

    private static int sum(final byte[] header) {
        var sum = 0;
        for (final var b : header) {
            sum += b & 0xFF;
        }
        return sum;
    }

    private static void put(final byte[] header, final int offset, final String value) {
        final var bytes = value.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(bytes, 0, header, offset, bytes.length);
    }
}
