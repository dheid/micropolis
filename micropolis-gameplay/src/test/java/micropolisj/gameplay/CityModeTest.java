package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** Whether a city is played in the classic or in the modern mode. */
class CityModeTest {

  private static City modernTown() {
    City city = TownFixture.town(5);
    city.getSettings().setMode(GameMode.MODERN);
    return city;
  }

  private static City opened(byte[] file) throws IOException {
    City city = new City(new Random(1));
    city.getStorage().open(new ByteArrayInputStream(file));
    return city;
  }

  @Test
  void aNewCityIsClassic() {
    assertThat(new City(new Random(1)).getSettings().getOptions().mode())
        .isEqualTo(GameMode.CLASSIC);
  }

  @Test
  void tellsTheListenersOnceWhenTheModeChanges() {
    City city = TownFixture.town(5);
    RecordingListener listener = new RecordingListener();
    city.getCityEvents().subscribe(listener);

    city.getSettings().setMode(GameMode.MODERN);

    assertThat(listener.getEvents()).containsExactly("options");
  }

  @Test
  void aSavedModernCityLoadsAsModern() throws IOException {
    byte[] saved = modernTown().getStorage().toBytes();

    assertThat(opened(saved).getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void loadingAClassicCityLeavesTheModernMode() throws IOException {
    City city = modernTown();

    city.getStorage().open(new ByteArrayInputStream(TownFixture.town(5).getStorage().toBytes()));

    assertThat(city.getSettings().getOptions().mode()).isEqualTo(GameMode.CLASSIC);
  }

  @Test
  void aCheckpointOfAModernCityRestoresAModernCity() {
    CityCheckpoint checkpoint = modernTown().getStorage().getCheckpoints().capture();
    City restored = new City(new Random(99));

    restored.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(restored.getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void aScenarioKeepsTheModeOfThePlayer() throws IOException {
    byte[] file = TownFixture.town(5).getStorage().toBytes();
    City city = modernTown();

    city.getStorage().openScenario(new ByteArrayInputStream(file), Scenario.BOSTON);

    assertThat(city.getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }
}
