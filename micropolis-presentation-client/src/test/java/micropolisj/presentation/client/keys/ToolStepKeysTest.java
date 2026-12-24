package micropolisj.presentation.client.keys;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ToolStepKeysTest {
  private final FakeToolSelection palette = new FakeToolSelection();
  private final ToolKeys keys = new ToolKeys(palette);

  @ParameterizedTest
  @CsvSource({
    "RESIDENTIAL, X, COMMERCIAL",
    "AIRPORT, X, RESIDENTIAL",
    "COMMERCIAL, Z, RESIDENTIAL",
    "RESIDENTIAL, Z, AIRPORT"
  })
  void stepsThroughTheToolsAndWrapsAround(MicropolisTool from, String key, MicropolisTool to) {
    palette.select(from);
    keys.pressed(Shortcut.withoutModifiers(key));

    assertThat(palette.selected()).isEqualTo(to);
  }

  @ParameterizedTest
  @CsvSource({"NUCLEAR, X, AIRPORT", "AIRPORT, Z, NUCLEAR"})
  void skipsAToolThatIsNotOffered(MicropolisTool from, String key, MicropolisTool to) {
    palette.remove(MicropolisTool.WIND);
    palette.remove(MicropolisTool.SOLAR);
    palette.remove(MicropolisTool.MUSEUM);
    palette.remove(MicropolisTool.CITY_HALL);
    palette.remove(MicropolisTool.LANDMARK);
    palette.remove(MicropolisTool.TRAIN_STATION);
    palette.remove(MicropolisTool.WIDE_ROADS);
    palette.remove(MicropolisTool.STAGE);
    palette.remove(MicropolisTool.LARGE_PARK);
    palette.select(from);
    keys.pressed(Shortcut.withoutModifiers(key));

    assertThat(palette.selected()).isEqualTo(to);
  }

  @ParameterizedTest
  @CsvSource({"X, RESIDENTIAL", "Z, AIRPORT"})
  void startsAtAnEndWithoutATool(String key, MicropolisTool to) {
    keys.pressed(Shortcut.withoutModifiers(key));

    assertThat(palette.selected()).isEqualTo(to);
  }
}
