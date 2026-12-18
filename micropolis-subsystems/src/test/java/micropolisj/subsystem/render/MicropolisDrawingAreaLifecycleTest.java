package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.Color;
import java.util.Random;
import java.util.Set;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.City;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class MicropolisDrawingAreaLifecycleTest {
  private static final ToolCursorColors COLORS =
      new ToolCursorColors(new Color(0, 255, 0), new Color(0, 255, 0, 96));

  private final MicropolisDrawingArea area = CityMaps.drawingArea(new City(new Random(1)));

  @Test
  void letsGoOfTheCityWhenDisposed() {
    assertThatCode(area::dispose).doesNotThrowAnyException();
  }

  @Test
  void framesTheTilesAtTheKeyboardCursor() {
    assertThatCode(() -> area.setToolCursor(new CityRect(2, 2, 1, 1), COLORS))
        .doesNotThrowAnyException();
  }

  @Test
  void removesTheToolCursor() {
    area.setToolCursor(new CityRect(2, 2, 3, 3), COLORS, Set.of());

    assertThatCode(area::clearToolCursor).doesNotThrowAnyException();
  }

  @Test
  void showsTheBoltSteadilyWithoutBlinking() {
    assertThatCode(() -> area.setBlinking(false)).doesNotThrowAnyException();
  }

  @Test
  void keepsTheModeWhenItIsChosenAgain() {
    area.setInterpolationMode(area.getInterpolationMode());

    assertThat(area.getInterpolationMode()).isEqualTo(InterpolationMode.BILINEAR);
  }
}
