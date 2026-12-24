package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** What a query sounds like: mostly the usual answer, now and then a joke. */
class BuildingVoicesTest {
  private static final CityLocation TILE = new CityLocation(20, 15);
  private static final int NUCLEAR = TileConstants.NUCLEAR;
  private static final int HOME = TileConstants.RZB;
  private static final String NUCLEAR_ANSWER = "voice-nuclear";
  private static final String SQUEAK = "joke-squeaky-toy";

  /** A tile of each kind of place that has a joke. */
  private static final int[] JOKING = {
    TileConstants.DIRT, TileConstants.RIVER, HOME, 427, 616, NUCLEAR, 774, 765, 418, 1104
  };

  /** Every number drawn from it is 0, so a joke is due each time. */
  private static final RandomGenerator ALWAYS = () -> 0;

  /** Every number drawn from it is 5, so no joke is due. */
  private static final RandomGenerator NEVER = () -> 5L << Integer.SIZE;

  private final NewSoundsFixture fixture = new NewSoundsFixture();

  private BuildingVoices voices(RandomGenerator random) {
    return new BuildingVoices(fixture.getSounds(), random, fixture.getClock()::get);
  }

  private void query(BuildingVoices voices, int... tiles) {
    for (int tile : tiles) {
      fixture.getClock().addAndGet(1000);
      voices.queried(tile, TILE, /* isBirdThere= */ false);
    }
  }

  @Test
  void answersWithTheVoiceOfTheBuilding() {
    query(voices(NEVER), NUCLEAR);

    assertThat(fixture.played()).containsExactly(NUCLEAR_ANSWER);
  }

  @Test
  void neverTellsTheSameJokeTwiceInARow() {
    query(voices(ALWAYS), NUCLEAR, NUCLEAR);

    assertThat(fixture.played()).containsExactly(SQUEAK, NUCLEAR_ANSWER);
  }

  @Test
  void tellsAJokeAgainAfterAnother() {
    query(voices(ALWAYS), NUCLEAR, HOME, NUCLEAR);

    assertThat(fixture.played()).containsExactly(SQUEAK, "joke-shower-song", SQUEAK);
  }

  @Test
  void tellsAboutOneJokeInTwentyAnswers() {
    BuildingVoices voices = voices(new Random(3));
    IntStream.range(0, 400).forEach(i -> query(voices, JOKING));

    assertThat(fixture.played().stream().filter(name -> name.startsWith("joke-")).count())
        .isBetween(140L, 220L);
  }

  @Test
  void answersAsUsualWhereTheJokeHasNoFile() {
    fixture.getMissing().add(SQUEAK);
    query(voices(ALWAYS), NUCLEAR);

    assertThat(fixture.played()).containsExactly(NUCLEAR_ANSWER);
  }

  @Test
  void letsABirdOverTheTileAnswer() {
    voices(ALWAYS).queried(HOME, TILE, /* isBirdThere= */ true);

    assertThat(fixture.played()).containsExactly("voice-bird");
  }

  @Test
  void doesNotPileUpTheAnswersOfManyQueries() {
    BuildingVoices voices = voices(NEVER);
    voices.queried(NUCLEAR, TILE, /* isBirdThere= */ false);
    fixture.getClock().addAndGet(599);
    voices.queried(HOME, TILE, /* isBirdThere= */ false);
    fixture.getClock().addAndGet(1);
    voices.queried(HOME, TILE, /* isBirdThere= */ false);

    assertThat(fixture.played()).containsExactly(NUCLEAR_ANSWER, "voice-home");
  }

  @Test
  void isSilentInTheClassicMode() {
    fixture.getSet().set(SoundSet.classic());
    query(voices(ALWAYS), NUCLEAR);

    assertThat(fixture.played()).isEmpty();
  }
}
