package micropolisj.presentation.playtest.verify;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.persistence.AtomicFile;

/**
 * The folder of the submitted runs: {@code <id>.json} and {@code <id>.moves} of each one, and
 * {@code <id>.verdict.json} beside them. The files come from strangers, so only regular files whose
 * names are ids are looked at, and no link is followed.
 */
@RequiredArgsConstructor
final class SubmissionFolder {

  static final String JSON = ".json";

  static final String MOVES = ".moves";

  static final String VERDICT = ".verdict.json";

  /** A submission as the server stores it. */
  static final String SUBMITTED_RUN = ".submission.json";

  static final String REMOVAL = ".removal.json";

  static final Pattern ID = Pattern.compile("[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}");

  private static final Pattern REMOVAL_NAME = Pattern.compile(ID.pattern() + "\\.[0-9a-f]{64}");

  private static final Pattern SUBMITTED =
      Pattern.compile("(" + ID.pattern() + ")\\.(?:json|moves)");

  private final Path folder;

  /**
   * The ids of the runs that have no verdict yet, in the order of the ids.
   *
   * @throws IOException if the folder cannot be read
   */
  List<String> openIds() throws IOException {
    try (Stream<Path> files = Files.list(folder)) {
      return files
          .filter(SubmissionFolder::isRegular)
          .flatMap(file -> idOf(file).stream())
          .distinct()
          .filter(id -> !Files.exists(folder.resolve(id + VERDICT), LinkOption.NOFOLLOW_LINKS))
          .sorted()
          .toList();
    }
  }

  /**
   * The ids of the regular files that are named {@code <id><ending>}, in their order.
   *
   * @throws IOException if the folder cannot be read
   */
  List<String> ids(String ending) throws IOException {
    return stems(ending).filter(stem -> ID.matcher(stem).matches()).toList();
  }

  /**
   * The names without {@value #REMOVAL} of the requests for removal, each {@code <id>.<SHA-256 of
   * its secret>}, as the server names them.
   *
   * @throws IOException if the folder cannot be read
   */
  List<String> removalNames() throws IOException {
    return stems(REMOVAL).filter(stem -> REMOVAL_NAME.matcher(stem).matches()).toList();
  }

  private Stream<String> stems(String ending) throws IOException {
    try (Stream<Path> files = Files.list(folder)) {
      return files
          .filter(SubmissionFolder::isRegular)
          .map(file -> String.valueOf(file.getFileName()))
          .filter(name -> name.endsWith(ending))
          .map(name -> name.substring(0, name.length() - ending.length()))
          .sorted()
          .toList()
          .stream();
    }
  }

  /**
   * The bytes of a file of a run, at most one more than the limit, so that the caller sees that it
   * is too large; empty if there is no regular file of this name.
   *
   * @throws UncheckedIOException if the file cannot be read
   */
  Optional<byte[]> read(String id, String ending, int limit) {
    Path file = folder.resolve(id + ending);
    if (!isRegular(file)) {
      return Optional.empty();
    }
    try (InputStream in = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
      return Optional.of(in.readNBytes(limit + 1));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** Writes a file of a run so that it is there as a whole or not at all. */
  void write(String id, String ending, byte[] content) throws IOException {
    AtomicFile.write(folder.resolve(id + ending), out -> out.write(content));
  }

  void write(String id, Verdict verdict) throws IOException {
    write(id, VERDICT, verdict.toJson());
  }

  private static boolean isRegular(Path file) {
    return Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS);
  }

  private static Optional<String> idOf(Path file) {
    Matcher name = SUBMITTED.matcher(String.valueOf(file.getFileName()));
    return name.matches() ? Optional.of(name.group(1)) : Optional.empty();
  }
}
