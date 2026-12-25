package micropolisj.presentation.client.score.challenge;

import java.util.Arrays;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreCategory;

/**
 * The categories that a friend can play on an ordinary map, with the numbers that codes keep. A
 * scenario has a map of its own, and the map of the week is started from the week.
 */
@RequiredArgsConstructor
enum ChallengeCategory {
  AFTER_10_YEARS(1, ScoreCategory.AFTER_10_YEARS),
  AFTER_25_YEARS(2, ScoreCategory.AFTER_25_YEARS),
  AFTER_50_YEARS(3, ScoreCategory.AFTER_50_YEARS),
  RACE_TO_10_000(4, ScoreCategory.RACE_TO_10_000),
  RACE_TO_50_000(5, ScoreCategory.RACE_TO_50_000),
  RACE_TO_100_000(6, ScoreCategory.RACE_TO_100_000);

  /** Never renumber a category or use the number of a removed one. */
  @Getter(AccessLevel.PACKAGE)
  private final int number;

  @Getter(AccessLevel.PACKAGE)
  private final ScoreCategory category;

  static Optional<ChallengeCategory> ofCategory(ScoreCategory category) {
    return Arrays.stream(values()).filter(known -> known.category == category).findFirst();
  }

  static Optional<ChallengeCategory> ofNumber(int number) {
    return Arrays.stream(values()).filter(known -> known.number == number).findFirst();
  }
}
