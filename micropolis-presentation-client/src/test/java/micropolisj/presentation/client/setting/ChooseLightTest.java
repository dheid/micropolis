package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** The player chooses the light of the map. */
class ChooseLightTest {
  private final FakePreferenceStore store = new FakePreferenceStore();
  private final AtomicInteger changed = new AtomicInteger();
  private final RecordingSettingsSurface surface = new RecordingSettingsSurface(2, 32);
  private final SettingsActions actions =
      new SettingsActions(new UserSettings(store), surface, changed::incrementAndGet);

  @Test
  void storesTheChosenLight() {
    actions.chooseLight(MapLight.NIGHT);

    assertThat(MapLight.chosenIn(new UserSettings(store).getOptions())).isEqualTo(MapLight.NIGHT);
  }

  @Test
  void tellsTheSurfaceThatALightWasChosen() {
    actions.chooseLight(MapLight.DAY);

    assertThat(surface.getCalls()).containsExactly("light chosen");
  }

  @Test
  void notifiesTheListener() {
    actions.chooseLight(MapLight.DAY);

    assertThat(changed).hasValue(1);
  }
}
