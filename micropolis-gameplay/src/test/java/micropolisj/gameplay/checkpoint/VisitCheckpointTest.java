package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class VisitCheckpointTest {

  @Test
  void aRestoredModernCityGoesOnWithTheSameVisits() {
    City original = TownFixture.town(7);
    original.getSettings().setMode(GameMode.MODERN);
    TownFixture.tick(original, 1237);
    CityCheckpoint checkpoint = original.getStorage().getCheckpoints().capture();
    TownFixture.tick(original, 500);
    City restored = new City(new Random(99));
    restored.getSettings().toggleDisasters();

    restored.getStorage().getCheckpoints().restore(checkpoint);
    TownFixture.tick(restored, 500);

    assertThat(restored.getStorage().getCheckpoints().capture())
        .isEqualTo(original.getStorage().getCheckpoints().capture());
  }
}
