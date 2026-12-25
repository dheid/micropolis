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

/** What the "new city" window is told of a text that the player entered. */
class ChallengeOfferTest {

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
  void takesACode() {
    assertThat(ChallengeReading.ofText(POINTS.write()).code()).contains(POINTS);
  }

  @Test
  void saysThatACodeHasATypingMistake() {
    String code = POINTS.write();

    assertThat(ChallengeReading.ofText(code.substring(0, code.length() - 1)).refusal())
        .startsWith("This code has a typing mistake.");
  }

  @Test
  void saysThatANewerGameMadeTheCode() {
    assertThat(ChallengeReading.ofText("MPC2-00000").refusal()).startsWith("A newer version");
  }

  @Test
  void saysThatATextIsNoCode() {
    assertThat(ChallengeReading.ofText("hello").refusal())
        .startsWith("This is not a challenge code.");
  }

  @Test
  void saysWhatIsPlayedAndWhatIsToBeat() {
    assertThat(offer().accept(POINTS).sentence())
        .isEqualTo("After 10 Years, Modern mode, Hard difficulty. Target: at least 9,000 points.");
  }

  @Test
  void saysTheTimeToBeatInARace() {
    ChallengeCode race =
        new ChallengeCode(42, 0, GameMode.CLASSIC, ScoreCategory.RACE_TO_10_000, 96);

    assertThat(offer().accept(race).sentence())
        .isEqualTo(
            "Race to 10,000 Residents, Classic mode, Easy difficulty. Target: 2 years or less.");
  }

  @Test
  void fixesTheDifficultyOfTheCode() {
    assertThat(offer().accept(POINTS).map().level()).isEqualTo(2);
  }
}
