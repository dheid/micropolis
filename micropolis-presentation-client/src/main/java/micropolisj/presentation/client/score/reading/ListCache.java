package micropolisj.presentation.client.score.reading;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.io.ByteSource;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.persistence.AtomicFile;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The copies of what was read last, each file as it was received, signature included, because a
 * file on the disk is no more to be trusted than one from the net. The time of a file is the time
 * it was read. A copy that is older than {@link #KEPT} is neither shown nor kept, so that an entry
 * that its player removed does not stay; together the copies take at most the given room. A failure
 * is logged and costs only a copy.
 */
@RequiredArgsConstructor
final class ListCache {

  private static final Logger LOG = LoggerFactory.getLogger(ListCache.class);

  private static final Duration KEPT = Duration.ofDays(14);

  /** Only the files of the lists, none of which can lie outside of the folder. */
  private static final Pattern PATH =
      Pattern.compile("(?:[a-z0-9-]+/)+(?:summary|page-[1-9][0-9]{0,8})\\.json");

  private static final Pattern PAGE = Pattern.compile("page-([1-9][0-9]{0,8})\\.json");

  private final Path folder;
  private final Clock clock;
  private final long maxBytes;
  private final Lock lock = new ReentrantLock();

  /** The copy of a file, if there is one that is not too old and not too large. */
  Optional<KeptFile> read(String path) {
    lock.lock();
    try {
      Path file = file(path);
      try {
        Instant readAt = Files.getLastModifiedTime(file, LinkOption.NOFOLLOW_LINKS).toInstant();
        try (InputStream in = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
          byte[] content = in.readNBytes(ListSource.MAX_BYTES + 1);
          if (!isOld(readAt) && content.length <= ListSource.MAX_BYTES) {
            return Optional.of(new KeptFile(ByteSource.wrap(content), readAt));
          }
        }
        delete(file);
      } catch (NoSuchFileException e) {
        return Optional.empty();
      } catch (IOException e) {
        LOG.warn("Cannot read the copy of a list", e);
      }
      return Optional.empty();
    } finally {
      lock.unlock();
    }
  }

  /** Keeps a file as it was received now, and drops the copies that are too old or too many. */
  void keep(String path, byte[] content) {
    lock.lock();
    try {
      Path file = file(path);
      try {
        Files.createDirectories(file.resolveSibling(""));
        AtomicFile.write(file, out -> out.write(content));
        Files.setLastModifiedTime(file, FileTime.from(clock.instant()));
        delete(DroppedTime.file(file));
        sweep();
      } catch (IOException | UncheckedIOException e) {
        LOG.warn("Cannot keep a copy of a list", e);
      }
    } finally {
      lock.unlock();
    }
  }

  /**
   * Drops the copy of a file that the server has no longer.
   *
   * @param updated when the dropped copy was written, so that no older file is taken after it,
   *     {@code null} if there was no copy
   */
  void forget(String path, @Nullable Instant updated) {
    lock.lock();
    try {
      Path file = file(path);
      delete(file);
      if (updated != null) {
        DroppedTime.keep(file, updated, clock.instant());
      }
    } finally {
      lock.unlock();
    }
  }

  /** When the copy that was dropped was written, as long as that is kept. */
  Optional<Instant> droppedTime(String path) {
    lock.lock();
    try {
      return DroppedTime.read(file(path))
          .filter(dropped -> !isOld(dropped.at()))
          .map(DroppedTime::updated);
    } finally {
      lock.unlock();
    }
  }

  /** Drops the copies of the pages of a list behind the given number of pages. */
  void forgetPagesAfter(String list, int pages) {
    lock.lock();
    try {
      Path pagesFolder = file(list + "/summary.json").resolveSibling("");
      try (Stream<Path> files = Files.list(pagesFolder)) {
        files.filter(file -> isPageAfter(file, pages)).forEach(ListCache::delete);
      } catch (NoSuchFileException e) {
        LOG.debug("No copies of {}", list);
      } catch (IOException | UncheckedIOException e) {
        LOG.warn("Cannot drop the copies of a list", e);
      }
    } finally {
      lock.unlock();
    }
  }

  private static boolean isPageAfter(Path file, int pages) {
    Matcher page = PAGE.matcher(String.valueOf(file.getFileName()));
    return page.matches() && Integer.parseInt(page.group(1)) > pages;
  }

  private Path file(String path) {
    checkArgument(PATH.matcher(path).matches(), "no file of a list: %s", path);
    return folder.resolve(path);
  }

  private boolean isOld(Instant readAt) {
    // a time in the future, after the clock was set back, counts as well
    return Duration.between(readAt, clock.instant()).abs().compareTo(KEPT) > 0;
  }

  private void sweep() throws IOException {
    List<CacheEntry> entries = new ArrayList<>();
    try (Stream<Path> files = Files.walk(folder)) {
      for (Path file :
          files.filter(f -> Files.isRegularFile(f, LinkOption.NOFOLLOW_LINKS)).toList()) {
        entries.add(CacheEntry.read(file));
      }
    }
    entries.sort(Comparator.comparing(CacheEntry::readAt).reversed());
    long size = 0;
    for (CacheEntry entry : entries) {
      size += entry.size();
      if (size > maxBytes || isOld(entry.readAt())) {
        delete(entry.file());
      }
    }
  }

  private static void delete(Path file) {
    try {
      Files.deleteIfExists(file);
    } catch (DirectoryNotEmptyException e) {
      LOG.warn("A folder stands where a copy of a list belongs", e);
    } catch (IOException e) {
      LOG.warn("Cannot delete the copy of a list", e);
    }
  }
}
