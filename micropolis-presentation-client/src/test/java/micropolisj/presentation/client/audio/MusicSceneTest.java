package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.maplook.light.DayPhase;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MusicSceneTest {
  private final SteppingClock clock = new SteppingClock();

  @ParameterizedTest
  @CsvSource({
    "TIME_OF_DAY, 04:59, NIGHT",
    "TIME_OF_DAY, 05:00, DAWN",
    "TIME_OF_DAY, 07:59, DAWN",
    "TIME_OF_DAY, 08:00, DAY",
    "TIME_OF_DAY, 17:00, DUSK",
    "TIME_OF_DAY, 19:59, DUSK",
    "TIME_OF_DAY, 20:00, NIGHT",
    "NIGHT, 12:00, NIGHT",
    "DAY, 23:00, DAY"
  })
  void takesTheTimeOfDayFromTheLightOfTheMap(MapLight light, LocalTime time, DayPhase phase) {
    clock.set(time);

    MusicScene scene =
        new MusicScene("city", GameMode.MODERN, 0, /* inhabited= */ true, light, disaster -> false);

    assertThat(scene.situationAt(clock).phase()).isEqualTo(phase);
  }

  @Test
  void readsANewCity() {
    City city = new City(new Random(1));
    Danger danger = new CityDanger(city.getMapSource(), city.getDisasters()::getFloodCnt);

    MusicScene scene =
        MusicScene.showing(
            city.getEvaluation(),
            city.getSettings(),
            city.getPopulation().getAsInt(),
            GameOptions.defaults(),
            danger);

    assertThat(scene)
        .isEqualTo(
            new MusicScene(
                city.getEvaluation(),
                city.getSettings().getOptions().mode(),
                0,
                /* inhabited= */ false,
                MapLight.chosenIn(GameOptions.defaults()),
                danger));
  }
}
