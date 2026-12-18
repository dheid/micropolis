package micropolisj.presentation.client.keys;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ToolKeysTest {
  private final FakeToolSelection palette = new FakeToolSelection();
  private final ToolKeys keys = new ToolKeys(palette);

  private boolean press(String key) {
    return keys.pressed(Shortcut.withoutModifiers(key));
  }

  @ParameterizedTest
  @CsvSource({"B, BULLDOZER", "R, ROADS", "P, WIRE", "T, RAIL", "Q, QUERY"})
  void takesUpTheToolOfAHeldKey(String key, MicropolisTool tool) {
    press(key);

    assertThat(palette.selected()).isEqualTo(tool);
  }

  @Test
  void returnsToTheToolFromBeforeOnRelease() {
    palette.select(MicropolisTool.PARK);
    press("R");
    keys.released("R");

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void putsTheToolDownIfThereWasNoneBefore() {
    press("R");
    keys.released("R");

    assertThat(palette.selected()).isNull();
  }

  @Test
  void theAutoRepeatDoesNotOverwriteTheRememberedTool() {
    palette.select(MicropolisTool.PARK);
    press("R");
    press("R");
    keys.released("R");

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void aSecondHeldKeyKeepsTheRememberedTool() {
    palette.select(MicropolisTool.PARK);
    press("R");
    press("B");
    keys.released("R");
    keys.released("B");

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void releasesTheHeldToolWhenTheWindowLosesTheFocus() {
    palette.select(MicropolisTool.PARK);
    press("R");
    keys.release();

    assertThat(palette.selected()).isEqualTo(MicropolisTool.PARK);
  }

  @Test
  void ignoresTheReleaseOfAnotherKey() {
    press("R");

    assertThat(keys.released("B")).isFalse();
  }

  @Test
  void leavesShortcutsWithModifiersAlone() {
    assertThat(
            keys.pressed(
                new Shortcut("Q", /* control= */ true, /* shift= */ false, /* alt= */ false)))
        .isFalse();
  }

  @Test
  void leavesOtherKeysAlone() {
    assertThat(press("A")).isFalse();
  }
}
