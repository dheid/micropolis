package micropolisj.presentation.client.score.listing;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The difficulty in the highscores window, without the letter that the menu gives it. */
class DifficultyWordingTest {

  private static final ScoreBoard BOARD =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  private final Locale before = Locale.getDefault();

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private static HighscoreChoice choice() {
    return HighscoreLabels.choice(List.of(BOARD), BOARD, ScoreFilter.DIFFICULTY);
  }

  private static List<DetailRow> rows() {
    ScoreEntry entry =
        new ScoreEntry(1, BOARD, 9000, LocalDate.of(2026, 12, 25), "Springfield", List.of());
    return ResultStory.told(List.of(entry), 0).rows();
  }

  @Test
  void namesTheChoiceWithoutItsMenuKeyInJapanese() {
    Locale.setDefault(Locale.JAPAN);

    assertThat(choice().label()).isEqualTo("\u96e3\u6613\u5ea6");
  }

  @Test
  void namesTheOptionsWithoutTheirMenuKeysInChinese() {
    Locale.setDefault(Locale.SIMPLIFIED_CHINESE);

    assertThat(choice().options()).contains("\u4e2d\u7b49");
  }

  @Test
  void tellsTheDifficultyWithoutItsMenuKeyInJapanese() {
    Locale.setDefault(Locale.JAPAN);

    assertThat(rows()).contains(new DetailRow("\u96e3\u6613\u5ea6", "\u4e2d\u7d1a"));
  }
}
