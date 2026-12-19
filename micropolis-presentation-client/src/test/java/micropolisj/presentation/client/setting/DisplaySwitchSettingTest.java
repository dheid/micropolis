package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DisplaySwitchSettingTest {
  private final FakePreferenceStore store = new FakePreferenceStore();
  private final UserSettings settings = new UserSettings(store);
  private final AtomicInteger changed = new AtomicInteger();
  private final SettingsActions actions =
      new SettingsActions(settings, new RecordingSettingsSurface(0, 16), changed::incrementAndGet);

  @ParameterizedTest
  @EnumSource(DisplaySwitch.class)
  void isOnAtFirstAsInTheOriginal(DisplaySwitch part) {
    assertThat(GameOptions.defaults().isOn(part)).isTrue();
  }

  @ParameterizedTest
  @EnumSource(DisplaySwitch.class)
  void staysOffAfterARestart(DisplaySwitch part) {
    actions.toggle(part);

    assertThat(new UserSettings(store).getOptions().isOn(part)).isFalse();
  }

  @Test
  void leavesTheOtherSwitchesOn() {
    actions.toggle(DisplaySwitch.MESSAGES);

    assertThat(settings.getOptions().switchedOff()).containsExactly(DisplaySwitch.MESSAGES);
  }

  @Test
  void isOnAgainAfterTheSecondToggle() {
    actions.toggle(DisplaySwitch.NOTICES);

    actions.toggle(DisplaySwitch.NOTICES);

    assertThat(settings.getOptions().switchedOff()).isEmpty();
  }

  @Test
  void tellsOfTheChange() {
    actions.toggle(DisplaySwitch.ANIMATION);

    assertThat(changed).hasValue(1);
  }
}
