package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

/**
 * The results that compare like with like: mode, difficulty and aids never mix on one board.
 *
 * @param category what is measured
 * @param subject the scenario or the week, and empty for the other categories
 * @param mode the mode the city was played in
 * @param level the difficulty of the city
 * @param aided whether the player used aids
 */
public record ScoreBoard(
    ScoreCategory category,
    String subject,
    GameMode mode,
    @JsonProperty(required = true)
        @JsonSerialize(converter = ScoreLevelName.class)
        @JsonDeserialize(converter = ScoreLevelNumber.class)
        int level,
    @JsonProperty(required = true) boolean aided) {

  private static final int MAX_SUBJECT_LENGTH = 100;

  /** Refuses values that no board has. */
  public ScoreBoard {
    checkNotNull(category);
    checkNotNull(mode);
    checkArgument(
        category.hasSubject() != subject.isEmpty(), "subject of %s: '%s'", category, subject);
    checkArgument(subject.length() <= MAX_SUBJECT_LENGTH, "subject too long");
    checkArgument(GameLevel.isValid(level), "unknown game level: %s", level);
  }
}
