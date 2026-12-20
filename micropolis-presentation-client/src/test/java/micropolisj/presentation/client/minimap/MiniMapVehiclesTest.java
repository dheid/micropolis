package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class MiniMapVehiclesTest {
  private final MiniMapModel model =
      new MiniMapModel(new City(new Random(1)).getMapSource(), new FakeViewport());
  private int changes;

  @Test
  void showsNoVehiclesAtFirst() {
    assertThat(model.isShowingVehicles()).isFalse();
  }

  @Test
  void tellsItsViewsWhenVehiclesAreSwitchedOn() {
    model.subscribe(() -> changes++);

    model.showVehicles(true);

    assertThat(changes).isOne();
  }
}
