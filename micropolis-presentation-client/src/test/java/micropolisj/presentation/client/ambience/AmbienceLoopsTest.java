package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Which loops are heard of a view, and how loud each one is by day and by night. */
class AmbienceLoopsTest {
  private static final int WOODS = 37;
  private static final int CLEARED_ZONE = 244;

  private final AmbienceStage stage = new AmbienceStage();

  @ParameterizedTest
  @CsvSource({
    "80, traffic-light",
    "144, traffic-dense",
    "37, birds-day",
    "40, birds-day",
    "625, machines-light",
    "643, machines-heavy",
    "454, crowd-murmur",
    "750, power-hum",
    "800, stadium-crowd"
  })
  void letsEachDistrictSoundLikeItself(int tile, String loop) {
    assertThat(stage.loopsOver(tile)).containsKey(loop);
  }

  @ParameterizedTest
  @CsvSource({
    "80, traffic-light, 0.40",
    "144, traffic-dense, 0.40",
    "37, crickets-night, 0.49",
    "625, machines-light, 0.46",
    "643, machines-heavy, 0.46",
    "454, crowd-murmur, 0.34",
    "750, power-hum, 0.40"
  })
  void isSofterAtNight(int tile, String loop, float level) {
    stage.setLight(MapLight.NIGHT);

    assertThat(stage.loopsOver(tile).get(loop)).isCloseTo(level, within(0.03f));
  }

  @Test
  void letsNoBirdSingAtNight() {
    stage.setLight(MapLight.NIGHT);

    assertThat(stage.loopsOver(WOODS)).doesNotContainKey("birds-day");
  }

  @Test
  void letsNoCricketChirpByDay() {
    assertThat(stage.loopsOver(WOODS)).doesNotContainKey("crickets-night");
  }

  @Test
  void followsTheTimeOfDayIfTheMapDoes() {
    // the clock of the stage shows half past eleven at night
    stage.setLight(MapLight.TIME_OF_DAY);

    assertThat(stage.loopsOver(WOODS)).containsKey("crickets-night");
  }

  @Test
  void isLouderTheMoreOfTheViewADistrictTakes() {
    stage.getCity().buildEverywhere(CLEARED_ZONE);
    stage.getCity().build(643, 0, 2);
    stage.begin();
    float few = stage.getOutput().getLoops().getOrDefault("machines-heavy", 0f);
    stage.getCity().build(643, 0, 6);
    stage.getScheduler().elapse();

    assertThat(stage.getOutput().getLoops().get("machines-heavy")).isGreaterThan(few * 1.4f);
  }

  @Test
  void hearsTheShoreBetweenLandAndWater() {
    stage.getCity().buildEverywhere(CLEARED_ZONE);
    stage.getCity().build(10, 15, 20);
    stage.begin();

    assertThat(stage.getOutput().getLoops()).containsKey("shore");
  }

  @Test
  void letsPollutedAirSilenceTheBirds() {
    stage.getCity().setPollution(120);

    assertThat(stage.loopsOver(WOODS)).doesNotContainKey("birds-day");
  }
}
