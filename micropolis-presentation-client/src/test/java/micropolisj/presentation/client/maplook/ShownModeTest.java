package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class ShownModeTest {
  private final City city = new City(new Random(1));

  @Test
  void showsClassicCityWithClassicSet() {
    assertThat(ShownMode.graphicsOf(city.getSettings().getOptions()))
        .isEqualTo(GraphicsSet.classic());
  }

  @Test
  void showsModernCityWithModernSet() {
    city.getSettings().setMode(GameMode.MODERN);

    assertThat(ShownMode.graphicsOf(city.getSettings().getOptions()))
        .isEqualTo(GraphicsSet.modern());
  }
}
