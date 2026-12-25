package micropolisj.presentation.client.score;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** What a board measures. Only results of the same category can be better or worse. */
@RequiredArgsConstructor
public enum ScoreCategory {
  /** The points at the end of the tenth year. */
  AFTER_10_YEARS(10),
  /** The points at the end of the 25th year. */
  AFTER_25_YEARS(25),
  /** The points at the end of the 50th year. */
  AFTER_50_YEARS(50),
  /** The weeks from the start until 10,000 people live in the city. */
  RACE_TO_10_000(0),
  /** The weeks from the start until 50,000 people live in the city. */
  RACE_TO_50_000(0),
  /** The weeks from the start until 100,000 people live in the city. */
  RACE_TO_100_000(0),
  /** The points with which a scenario was won. */
  SCENARIO(0),
  /** The points after ten years on the map of the week. */
  WEEKLY(10);

  /** The years after which the points are noted, 0 for a category that is not one of years. */
  @Getter private final int years;

  /** Whether the value is a time, so that less is better. */
  public boolean isRace() {
    return this == RACE_TO_10_000 || this == RACE_TO_50_000 || this == RACE_TO_100_000;
  }

  /**
   * Compares two values of this category: negative if the first is the better one, so that sorting
   * lists the best first. A race is better the shorter it is, points are better the more they are.
   */
  public int compare(int first, int second) {
    return switch (this) {
      case RACE_TO_10_000, RACE_TO_50_000, RACE_TO_100_000 -> Integer.compare(first, second);
      case AFTER_10_YEARS, AFTER_25_YEARS, AFTER_50_YEARS, SCENARIO, WEEKLY ->
          Integer.compare(second, first);
    };
  }

  /** Whether each subject, a scenario or a week, has a board of its own. */
  boolean hasSubject() {
    return this == SCENARIO || this == WEEKLY;
  }
}
