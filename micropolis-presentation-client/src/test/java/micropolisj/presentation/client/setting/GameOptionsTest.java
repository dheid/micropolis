package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class GameOptionsTest {

  @Test
  void changesOnlyTheSound() {
    assertThat(GameOptions.defaults().withSound(false))
        .isEqualTo(
            new GameOptions(
                /* sound= */ false,
                /* toolSounds= */ false,
                /* interfaceSounds= */ true,
                /* effectsVolume= */ 80,
                /* ambience= */ true,
                /* ambienceVolume= */ 80,
                /* music= */ true,
                /* musicVolume= */ 60,
                /* classicModeMusic= */ false,
                MusicStyle.MODERN,
                0,
                "",
                16,
                InterpolationMode.BILINEAR,
                /* reducedMotion= */ false,
                0,
                /* autosave= */ true,
                /* checkpoint= */ true,
                /* pauseInBackground= */ true,
                BatterySaver.ON_BATTERY,
                InterfaceTheme.LIGHT,
                WheelMode.AUTOMATIC,
                /* resumeLastCity= */ false,
                /* praise= */ true,
                /* explanations= */ true,
                /* hints= */ true,
                /* undo= */ false,
                /* announceScenario= */ false,
                /* pieMenu= */ true,
                /* toolPreview= */ false,
                /* updateCheck= */ false,
                /* onlineScores= */ false,
                /* cityClassProgress= */ false,
                /* miniMapVehicles= */ true,
                /* compareWithBestCity= */ true,
                GameMode.MODERN,
                /* switchedOff= */ Set.of(),
                EffectQuality.HIGH,
                /* effectsOn= */ EffectPresets.onByDefault()));
  }

  @Test
  void changesOnlyTheInterpolationMode() {
    assertThat(GameOptions.defaults().withInterpolation(InterpolationMode.NEAREST_NEIGHBOR))
        .isEqualTo(
            new GameOptions(
                /* sound= */ true,
                /* toolSounds= */ false,
                /* interfaceSounds= */ true,
                /* effectsVolume= */ 80,
                /* ambience= */ true,
                /* ambienceVolume= */ 80,
                /* music= */ true,
                /* musicVolume= */ 60,
                /* classicModeMusic= */ false,
                MusicStyle.MODERN,
                0,
                "",
                16,
                InterpolationMode.NEAREST_NEIGHBOR,
                /* reducedMotion= */ false,
                0,
                /* autosave= */ true,
                /* checkpoint= */ true,
                /* pauseInBackground= */ true,
                BatterySaver.ON_BATTERY,
                InterfaceTheme.LIGHT,
                WheelMode.AUTOMATIC,
                /* resumeLastCity= */ false,
                /* praise= */ true,
                /* explanations= */ true,
                /* hints= */ true,
                /* undo= */ false,
                /* announceScenario= */ false,
                /* pieMenu= */ true,
                /* toolPreview= */ false,
                /* updateCheck= */ false,
                /* onlineScores= */ false,
                /* cityClassProgress= */ false,
                /* miniMapVehicles= */ true,
                /* compareWithBestCity= */ true,
                GameMode.MODERN,
                /* switchedOff= */ Set.of(),
                EffectQuality.HIGH,
                /* effectsOn= */ EffectPresets.onByDefault()));
  }

  @Test
  void changesOnlyDifficultyAndZoom() {
    assertThat(GameOptions.defaults().withDifficultyAndZoom(2, 24))
        .isEqualTo(
            new GameOptions(
                /* sound= */ true,
                /* toolSounds= */ false,
                /* interfaceSounds= */ true,
                /* effectsVolume= */ 80,
                /* ambience= */ true,
                /* ambienceVolume= */ 80,
                /* music= */ true,
                /* musicVolume= */ 60,
                /* classicModeMusic= */ false,
                MusicStyle.MODERN,
                2,
                "",
                24,
                InterpolationMode.BILINEAR,
                /* reducedMotion= */ false,
                0,
                /* autosave= */ true,
                /* checkpoint= */ true,
                /* pauseInBackground= */ true,
                BatterySaver.ON_BATTERY,
                InterfaceTheme.LIGHT,
                WheelMode.AUTOMATIC,
                /* resumeLastCity= */ false,
                /* praise= */ true,
                /* explanations= */ true,
                /* hints= */ true,
                /* undo= */ false,
                /* announceScenario= */ false,
                /* pieMenu= */ true,
                /* toolPreview= */ false,
                /* updateCheck= */ false,
                /* onlineScores= */ false,
                /* cityClassProgress= */ false,
                /* miniMapVehicles= */ true,
                /* compareWithBestCity= */ true,
                GameMode.MODERN,
                /* switchedOff= */ Set.of(),
                EffectQuality.HIGH,
                /* effectsOn= */ EffectPresets.onByDefault()));
  }

  @Test
  void movesByDefault() {
    assertThat(GameOptions.defaults().reducedMotion()).isFalse();
  }

  @Test
  void holdsBackPraiseThatIsSwitchedOff() {
    assertThat(GameOptions.defaults().withPraise(false).shows(MicropolisMessage.CRIME_SOLVED))
        .isFalse();
  }

  @Test
  void showsOtherMessagesWithoutPraise() {
    assertThat(GameOptions.defaults().withPraise(false).shows(MicropolisMessage.HIGH_CRIME))
        .isTrue();
  }

  @Test
  void holdsBackExplanationsThatAreSwitchedOff() {
    assertThat(
            GameOptions.defaults()
                .withExplanations(false)
                .shows(MicropolisMessage.POPULATION_DROP_BLACKOUT))
        .isFalse();
  }

  @Test
  void explainsByDefault() {
    assertThat(GameOptions.defaults().shows(MicropolisMessage.POPULATION_DROP_BLACKOUT)).isTrue();
  }

  @Test
  void undoIsOffByDefault() {
    assertThat(GameOptions.defaults().undo()).isFalse();
  }

  @Test
  void praisesByDefault() {
    assertThat(GameOptions.defaults().shows(MicropolisMessage.CRIME_SOLVED)).isTrue();
  }
}
