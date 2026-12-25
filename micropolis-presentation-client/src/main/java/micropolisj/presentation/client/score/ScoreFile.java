package micropolisj.presentation.client.score;

import com.fasterxml.jackson.annotation.Nulls;
import com.google.common.io.ByteStreams;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.persistence.AtomicFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * The file {@code scores.json} in the folder of the game, which keeps the results of the player.
 * Its content is untrusted. A file that cannot be read is moved out of the way and never
 * overwritten.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class ScoreFile {

  private static final Logger LOG = LoggerFactory.getLogger(ScoreFile.class);

  private static final String NAME = "scores.json";

  private static final int VERSION = 1;

  private static final int MAX_BYTES = 5 * 1024 * 1024;

  private static final JsonMapper JSON =
      JsonMapper.builder()
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
          .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
          .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
          .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
          .changeDefaultNullHandling(nulls -> nulls.withContentNulls(Nulls.FAIL))
          .build();

  private final Path folder;

  /** Dates the files that are set aside. */
  private final Clock clock;

  /** Set if an unreadable file could not be moved away, which then stays as it is. */
  private boolean blocked;

  /** The results the file keeps; none if there is no file or it cannot be read. */
  public LocalScores read() {
    LocalScores scores = new LocalScores();
    Path file = folder.resolve(NAME);
    if (Files.notExists(file)) {
      return scores;
    }
    try {
      byte[] content = contentOf(file);
      entriesOf(content).forEach(scores::add);
      partOf(content, ChallengeDocument.class, ChallengeDocument::targets)
          .forEach(scores.getChallenges()::keep);
      partOf(content, SeenRunDocument.class, SeenRunDocument::runs)
          .forEach(run -> scores.getSeenRuns().keep(run.runId(), run.years()));
      partOf(content, SubmissionDocument.class, ScoreFile::publicationsOf)
          .forEach(scores.getSubmissions()::keep);
    } catch (IOException | JacksonException e) {
      if (LOG.isWarnEnabled()) {
        LOG.warn("Cannot read the highscores in {}: {}", file, e.getClass().getSimpleName());
      }
      setAside(file);
    }
    return scores;
  }

  /**
   * Replaces the file with the given results.
   *
   * @throws IOException if writing fails, if the results are too many to be read again, or if an
   *     unreadable file is in the way; the file is unchanged then
   */
  public void write(LocalScores scores) throws IOException {
    Path file = folder.resolve(NAME);
    if (blocked) {
      throw new IOException("Not replacing the file that cannot be read: " + file);
    }
    List<ScoreEntry> entries =
        scores.boards().stream().flatMap(board -> scores.entries(board).stream()).toList();
    byte[] content =
        JSON.writeValueAsBytes(
            new ScoreDocument(
                VERSION,
                entries,
                scores.getChallenges().all(),
                scores.getSeenRuns().all(),
                scores.getSubmissions().all()));
    if (content.length > MAX_BYTES) {
      throw new IOException("Too many results for the file: " + file);
    }
    Files.createDirectories(folder);
    AtomicFile.write(file, out -> out.write(content));
  }

  private static byte[] contentOf(Path file) throws IOException {
    byte[] content;
    try (InputStream in = Files.newInputStream(file)) {
      content = ByteStreams.toByteArray(ByteStreams.limit(in, MAX_BYTES + 1L));
    }
    if (content.length > MAX_BYTES) {
      throw new IOException("The file is larger than " + MAX_BYTES + " bytes");
    }
    return content;
  }

  private static List<ScoreEntry> entriesOf(byte[] content) throws IOException {
    ScoreDocument document = JSON.readValue(content, ScoreDocument.class);
    if (document == null) {
      throw new IOException("The file holds no highscores");
    }
    return document.entriesUpTo(VERSION);
  }

  /** A further part of the file, none if it cannot be read. */
  private static <D, T> List<T> partOf(
      byte[] content, Class<D> document, Function<D, List<T>> part) {
    try {
      return part.apply(JSON.readValue(content, document));
    } catch (JacksonException e) {
      if (LOG.isWarnEnabled()) {
        LOG.warn(
            "Cannot read a part of the highscores: {}, {}", document, e.getClass().getSimpleName());
      }
      return List.of();
    }
  }

  private static List<Submission> publicationsOf(SubmissionDocument document) {
    List<Object> members = document.submissions();
    return members == null
        ? List.of()
        : members.stream().flatMap(member -> publicationOf(member).stream()).toList();
  }

  private static Optional<Submission> publicationOf(Object member) {
    try {
      return Optional.of(JSON.convertValue(member, Submission.class));
    } catch (JacksonException | IllegalArgumentException e) {
      // the message can quote the deletion key, so only the kind of the damage is logged
      if (LOG.isWarnEnabled()) {
        LOG.warn("Cannot read a publication of the highscores: {}", e.getClass().getSimpleName());
      }
      return Optional.empty();
    }
  }

  private void setAside(Path file) {
    String name = NAME + ".unreadable-" + LocalDate.now(clock);
    Path kept = folder.resolve(name);
    for (int number = 2; Files.exists(kept, LinkOption.NOFOLLOW_LINKS); number++) {
      kept = folder.resolve(name + "-" + number);
    }
    try {
      Files.move(file, kept);
      if (LOG.isWarnEnabled()) {
        LOG.warn("Kept the highscores that cannot be read as {}", kept);
      }
    } catch (IOException e) {
      blocked = true;
      if (LOG.isWarnEnabled()) {
        LOG.warn("Cannot keep the highscores that cannot be read as {}", kept, e);
      }
    }
  }
}
