package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.List;
import micropolisj.gameplay.run.RunState;
import org.jspecify.annotations.Nullable;

/**
 * The result of a run on one board. It comes from a file too, so every value is checked.
 *
 * @param runId tells two runs apart
 * @param board the board it counts on
 * @param value the points or weeks, as the category of the board says
 * @param day the day the result was reached
 * @param cityName the name of the city
 * @param course the points of every year so far, the oldest first, for comparisons
 * @param origin where the run began, {@code null} for results of a file without it
 * @param facts what the city was like, {@code null} for results of a file without it
 */
public record ScoreEntry(
    @JsonProperty(required = true) long runId,
    ScoreBoard board,
    @JsonProperty(required = true) int value,
    LocalDate day,
    String cityName,
    List<Integer> course,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable RunOrigin origin,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable RunFacts facts) {

  /** As long as the name of a file can be. */
  private static final int MAX_NAME_LENGTH = 255;

  private static final int MAX_YEAR = 9999;

  /** A result of which nobody knows where the run began. */
  public ScoreEntry(
      long runId,
      ScoreBoard board,
      int value,
      LocalDate day,
      String cityName,
      List<Integer> course) {
    this(runId, board, value, day, cityName, course, /* origin= */ null);
  }

  /** A result of which nobody knows what the city was like. */
  public ScoreEntry(
      long runId,
      ScoreBoard board,
      int value,
      LocalDate day,
      String cityName,
      List<Integer> course,
      @Nullable RunOrigin origin) {
    this(runId, board, value, day, cityName, course, origin, /* facts= */ null);
  }

  /** Refuses values that no result has and keeps a copy of the course. */
  public ScoreEntry {
    checkNotNull(board);
    checkArgument(value >= 0, "negative value: %s", value);
    checkArgument(day.getYear() > 0 && day.getYear() <= MAX_YEAR, "impossible day: %s", day);
    checkArgument(cityName.length() <= MAX_NAME_LENGTH, "name of the city too long");
    course = List.copyOf(course);
    checkArgument(course.size() <= RunState.MAX_YEARS, "too many years: %s", course.size());
    checkArgument(course.stream().allMatch(points -> points >= 0), "negative points in the course");
  }
}
