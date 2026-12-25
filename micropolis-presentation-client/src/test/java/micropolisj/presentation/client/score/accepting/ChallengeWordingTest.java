package micropolisj.presentation.client.score.accepting;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.util.Locale;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.challenge.ChallengeCode;
import micropolisj.presentation.client.score.keeping.KeptScores;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The difficulty in the sentence of a challenge, without the letter that the menu gives it. */
class ChallengeWordingTest {

  private static final ChallengeCode POINTS =
      new ChallengeCode(42, 2, GameMode.MODERN, ScoreCategory.AFTER_10_YEARS, 9000);

  private final Locale before = Locale.getDefault();

  @TempDir private Path folder;

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private ChallengeOffer offer() {
    return new FixedMapOffers(
            Clock.systemUTC(),
            new KeptScores(folder, Clock.systemUTC(), Runnable::run),
            Runnable::run)
        .challenge(() -> new City(new Random(2)), (city, name) -> {}, () -> 8L);
  }

  @Test
  void namesTheDifficultyWithoutItsMenuKeyInJapanese() {
    Locale.setDefault(Locale.JAPAN);

    assertThat(offer().accept(POINTS).sentence()).contains("\u4e0a\u7d1a").doesNotContain("(H)");
  }

  @Test
  void namesTheDifficultyWithoutItsMenuKeyInChinese() {
    Locale.setDefault(Locale.SIMPLIFIED_CHINESE);

    assertThat(offer().accept(POINTS).sentence()).contains("\u56f0\u96be").doesNotContain("(H)");
  }
}
