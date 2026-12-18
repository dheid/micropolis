package micropolisj.presentation.client.keys;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ContentKeysTest {
  private final List<String> calls = new ArrayList<>();
  private final ContentKeys keys =
      new ContentKeys(
          step -> calls.add("zoom " + step),
          () -> calls.add("escape"),
          () -> calls.add("pause"),
          speed -> calls.add(speed.name()));

  private boolean press(String shortcut) {
    return keys.pressed(Shortcut.parse(shortcut));
  }

  @ParameterizedTest
  @CsvSource({"ADD, 1", "shift EQUALS, 1", "SUBTRACT, -1", "MINUS, -1"})
  void zoomsWithTheAdditionalKeys(String shortcut, int step) {
    press(shortcut);

    assertThat(calls).containsExactly("zoom " + step);
  }

  @Test
  void pausesWithThePauseKey() {
    press("PAUSE");

    assertThat(calls).containsExactly("pause");
  }

  @Test
  void escapes() {
    press("ESCAPE");

    assertThat(calls).containsExactly("escape");
  }

  @ParameterizedTest
  @CsvSource({
    "0, PAUSED",
    "NUMPAD0, PAUSED",
    "1, SUPER_SLOW",
    "2, SLOW",
    "3, NORMAL",
    "NUMPAD4, FAST",
    "5, SUPER_FAST",
    "NUMPAD5, SUPER_FAST"
  })
  void choosesTheSpeedWithTheDigits(String shortcut, Speed speed) {
    press(shortcut);

    assertThat(calls).containsExactly(speed.name());
  }

  @Test
  void leavesOtherKeysAlone() {
    assertThat(press("A")).isFalse();
  }
}
