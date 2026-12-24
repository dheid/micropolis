package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Which single sounds are heard within ten minutes, and where from. */
class AmbienceSinglesTest {
  private static final int TEN_MINUTES = 600;
  private static final int CLOSE = 48;
  private static final int CLEARED_ZONE = 244;
  private static final int FACTORY = 643;
  private static final int WOODS = 37;

  private final AmbienceStage stage = new AmbienceStage();

  private List<String> singlesOver(int tile) {
    stage.loopsOver(tile);
    stage.pass(TEN_MINUTES);
    return stage.getOutput().getSingles();
  }

  @ParameterizedTest
  @CsvSource({
    "37, bird-call",
    "37, woodpecker",
    "40, children-playing",
    "249, children-playing",
    "249, bird-call",
    "643, steam",
    "625, metal-clank",
    "445, shop-door-bell",
    "463, bicycle-bell",
    "698, buoy-bell",
    "750, power-crackle"
  })
  void hearsTheSmallSoundsOfAPlaceCloseUp(int tile, String sound) {
    stage.zoomTo(CLOSE);

    assertThat(singlesOver(tile)).contains(sound);
  }

  @Test
  void hearsOnlyWhatCarriesFromTheMiddle() {
    assertThat(singlesOver(FACTORY)).containsOnly("factory-whistle");
  }

  @Test
  void hearsNoSingleSoundFromAfar() {
    stage.zoomTo(8);
    stage.getCity().getSprites().add(new StagedSprite(SpriteKind.TRA, 10, 10));

    assertThat(singlesOver(FACTORY)).isEmpty();
  }

  @Test
  void hearsTheOwlInsteadOfTheBirdsAtNight() {
    stage.zoomTo(CLOSE);
    stage.setLight(MapLight.NIGHT);

    assertThat(singlesOver(WOODS)).containsOnly("owl-night");
  }

  @Test
  void hearsNoBirdInPollutedAir() {
    stage.zoomTo(CLOSE);
    stage.getCity().setPollution(200);

    assertThat(singlesOver(WOODS)).isEmpty();
  }

  @Test
  void isSofterAtNight() {
    stage.setLight(MapLight.NIGHT);
    stage.getCity().getSprites().add(new StagedSprite(SpriteKind.TRA, 0, 10));
    singlesOver(CLEARED_ZONE);

    // the level of the middle zoom, 3 dB down
    assertThat(stage.getOutput().getSingleLevels()).containsOnly(0.6f * 0.7f);
  }
}
