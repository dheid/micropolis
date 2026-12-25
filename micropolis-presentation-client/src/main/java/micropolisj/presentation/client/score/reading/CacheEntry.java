package micropolisj.presentation.client.score.reading;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;

/** A file of the cache as the sweep sees it. */
record CacheEntry(Path file, long size, Instant readAt) {

  static CacheEntry read(Path file) throws IOException {
    BasicFileAttributes attributes =
        Files.readAttributes(file, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
    return new CacheEntry(file, attributes.size(), attributes.lastModifiedTime().toInstant());
  }
}
