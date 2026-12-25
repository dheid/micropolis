package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/** The folders of a checker and its runs of {@link BuildLists}, one after the other. */
final class Checker {

  /** A Tuesday in the week 2027-W01. */
  static final Instant NOW = Instant.parse("2027-01-05T12:00:00Z");

  private static final KeyPair KEYS = KeyFiles.pair();

  private final Path root;

  private final Path arrivals;

  private final Path keyFile;

  private int builds;

  @Setter private @Nullable Path previousEntries;

  Checker(Path root) {
    this.root = root;
    arrivals = root.resolve("arrivals");
    keyFile = root.resolve("key.pem");
    try {
      Files.createDirectories(arrivals);
      KeyFiles.write(keyFile, KEYS.getPrivate());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  void put(String file, String content) {
    try {
      Files.writeString(arrivals.resolve(file), content, UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  void arrive(Arrival arrival) {
    put(arrival.id() + ".submission.json", arrival.json());
  }

  void verdict(String id, String json) {
    put(id + SubmissionFolder.VERDICT, json);
  }

  /** A submission with the verdict that accepts it. */
  void accept(Arrival arrival) {
    arrive(arrival);
    verdict(
        arrival.id(),
        "{\"accepted\":true,\"value\":"
            + arrival.value()
            + ",\"facts\":{\"population\":2280,\"taxRate\":7,\"aids\":[]}}");
  }

  void remove(String id, String secret) {
    put(
        id + "." + Arrival.sha256(secret) + ".removal.json",
        "{\"id\":\"" + id + "\",\"secret\":\"" + secret + "\"}");
  }

  /** Empties the folder, as the courier does once everything is stored. */
  void clear() {
    try (DirectoryStream<Path> files = Files.newDirectoryStream(arrivals)) {
      for (Path file : files) {
        Files.delete(file);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** One run at {@link #NOW}. */
  Lists build() {
    return build(NOW);
  }

  /** One run, which goes on from the entries of the last one that worked. */
  Lists build(Instant now) {
    builds++;
    Path out = root.resolve("out-" + builds);
    int status = run(now, out, previousEntries);
    if (status == 0) {
      previousEntries = out.resolve("entries.json");
    }
    return new Lists(out, status, KEYS.getPublic());
  }

  int run(Instant now, Path out, @Nullable Path previous) {
    String[] options = {"--submissions=" + arrivals, "--out=" + out};
    if (previous != null) {
      options = new String[] {options[0], options[1], "--entries=" + previous};
    }
    return BuildLists.run(
        options,
        name -> "MICROPOLIS_SCORE_KEY".equals(name) ? keyFile.toString() : null,
        Clock.fixed(now, ZoneOffset.UTC));
  }
}
