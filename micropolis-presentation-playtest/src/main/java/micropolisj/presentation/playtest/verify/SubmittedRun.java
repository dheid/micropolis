package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Splitter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;
import micropolisj.presentation.client.score.BoardPath;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.online.ListedName;
import micropolisj.presentation.client.score.online.Platform;
import org.jspecify.annotations.Nullable;

/**
 * A run as the server stores it: the fields that a game sent and the day the server took them. The
 * server has checked their form, and every one is checked here again.
 *
 * @param key the SHA-256 of the deletion key
 * @param board the path of the board
 * @param value what the player says; only the replay counts
 * @param name the public name as {@code <adjective>-<noun>-<number>}
 * @param day the day the server took the run, as {@code yyyy-MM-dd}
 * @param moves the record as Base64 with the URL alphabet
 */
record SubmittedRun(
    @JsonProperty(required = true) String id,
    @JsonProperty(required = true) String key,
    @JsonProperty(required = true) String game,
    @JsonProperty(required = true) String board,
    @JsonProperty(required = true) int value,
    @JsonProperty(required = true) String name,
    @JsonProperty(required = true) Platform platform,
    @Nullable String country,
    @Nullable String group,
    @JsonProperty(required = true) String day,
    @JsonProperty(required = true) String moves) {

  /** The moves are at most 1 MiB as Base64, and the rest is below 1,000 bytes. */
  static final int MAX_BYTES = 1_500_000;

  /** A map of the week closes seven days after its week, which ends six days after its Monday. */
  private static final int LAST_DAY_OF_WEEKLY = 6 + 7;

  private static final Pattern HASH = Pattern.compile("[0-9a-f]{64}");

  private static final Pattern VERSION =
      Pattern.compile("(?:(?:0|[1-9][0-9]{0,3})\\.){2}(?:0|[1-9][0-9]{0,3})");

  private static final Pattern NAME = Pattern.compile("(?:[0-9]{1,3}-){2}[0-9]{4}");

  private static final Pattern COUNTRY = Pattern.compile("[A-Z]{2}");

  private static final Pattern DAY = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");

  SubmittedRun {
    checkArgument(SubmissionFolder.ID.matcher(id).matches(), "id");
    checkArgument(HASH.matcher(key).matches(), "key");
    checkArgument(VERSION.matcher(game).matches(), "game");
    checkArgument(BoardPath.read(board).isPresent(), "board");
    checkArgument(value >= 0, "value");
    checkArgument(NAME.matcher(name).matches(), "name");
    checkArgument(country == null || COUNTRY.matcher(country).matches(), "country");
    checkArgument(group == null || HASH.matcher(group).matches(), "group");
    checkArgument(DAY.matcher(day).matches(), "day");
    checkArgument(moves.length() <= MAX_BYTES, "moves");
  }

  /**
   * The run of the file of an id, with every field usable.
   *
   * @throws tools.jackson.core.JacksonException if the bytes hold none
   * @throws IllegalArgumentException if a field is wrong or names another id
   */
  static SubmittedRun parse(String id, byte[] json) {
    checkArgument(json.length <= MAX_BYTES, "too large");
    SubmittedRun run = StrictJson.read(json, SubmittedRun.class);
    checkArgument(run.id.equals(id), "another id");
    // fail now rather than when a list is built
    run.publicName();
    run.submittedOn();
    run.decodedMoves();
    return run;
  }

  /** Whether the run came after its board had closed, seven days after its week. */
  boolean isTooLate() {
    ScoreBoard played = scoreBoard();
    if (played.category() != ScoreCategory.WEEKLY) {
      return false;
    }
    LocalDate monday = LocalDate.parse(played.subject() + "-1", DateTimeFormatter.ISO_WEEK_DATE);
    return submittedOn().isAfter(monday.plusDays(LAST_DAY_OF_WEEKLY));
  }

  ScoreBoard scoreBoard() {
    return BoardPath.read(board).orElseThrow();
  }

  ListedName publicName() {
    List<String> parts = Splitter.on('-').splitToList(name);
    return new ListedName(
        Integer.parseInt(parts.get(0)),
        Integer.parseInt(parts.get(1)),
        Integer.parseInt(parts.get(2)));
  }

  LocalDate submittedOn() {
    try {
      return LocalDate.parse(day);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("no such day", e);
    }
  }

  byte[] decodedMoves() {
    return Base64.getUrlDecoder().decode(moves);
  }
}
