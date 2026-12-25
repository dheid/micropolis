package micropolisj.presentation.client.score.reading;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * What stays of a dropped copy of a list: a file beside it that says when the dropped one was
 * written. A failure is logged and costs only the file.
 *
 * @param updated when the dropped copy was written
 * @param at when it was dropped
 */
record DroppedTime(Instant updated, Instant at) {

  private static final Logger LOG = LoggerFactory.getLogger(DroppedTime.class);

  /** A time as text is shorter. */
  private static final int MAX_BYTES = 64;

  static Path file(Path copy) {
    return copy.resolveSibling(copy.getFileName() + ".dropped");
  }

  static void keep(Path copy, Instant updated, Instant now) {
    Path dropped = file(copy);
    try {
      Files.write(dropped, updated.toString().getBytes(US_ASCII));
      Files.setLastModifiedTime(dropped, FileTime.from(now));
    } catch (IOException e) {
      LOG.warn("Cannot keep the time of a dropped copy", e);
    }
  }

  static Optional<DroppedTime> read(Path copy) {
    Path dropped = file(copy);
    try {
      Instant at = Files.getLastModifiedTime(dropped, LinkOption.NOFOLLOW_LINKS).toInstant();
      try (InputStream in = Files.newInputStream(dropped, LinkOption.NOFOLLOW_LINKS)) {
        Instant updated = Instant.parse(new String(in.readNBytes(MAX_BYTES), US_ASCII));
        return Optional.of(new DroppedTime(updated, at));
      }
    } catch (NoSuchFileException e) {
      return Optional.empty();
    } catch (IOException | DateTimeParseException e) {
      LOG.warn("Cannot read the time of a dropped copy", e);
      return Optional.empty();
    }
  }
}
