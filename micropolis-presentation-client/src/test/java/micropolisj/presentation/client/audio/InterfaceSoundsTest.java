package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundPlacement;
import org.junit.jupiter.api.Test;

/** Which sound the interface answers with, and when it is silent. */
class InterfaceSoundsTest {
  private final InterfaceSoundsFixture fixture = new InterfaceSoundsFixture();
  private final InterfaceSounds sounds = fixture.getSounds();

  @Test
  void clicksAfterTheActionHasRun() {
    List<List<String>> heardDuringTheAction = new ArrayList<>();

    sounds.click(() -> heardDuringTheAction.add(fixture.played()));
    heardDuringTheAction.add(fixture.played());

    assertThat(heardDuringTheAction).containsExactly(List.of(), List.of("modern/ui-click"));
  }

  @Test
  void ticksForASwitch() {
    sounds.toggle(() -> {});

    assertThat(fixture.played()).containsExactly("modern/ui-toggle");
  }

  @Test
  void stepsUpAndDownWithADialog() {
    sounds.dialogOpened();
    fixture.later();
    sounds.dialogClosed();

    assertThat(fixture.played()).containsExactly("modern/ui-dialog-open", "modern/ui-dialog-close");
  }

  @Test
  void comesFromTheMiddleAtTheVolumeOfTheEffects() {
    fixture.getVolume().set(50);

    sounds.click(() -> {});

    assertThat(fixture.getCues())
        .singleElement()
        .extracting(SoundCue::level, SoundCue::placement)
        .containsExactly(0.5f, SoundPlacement.CENTRED);
  }

  @Test
  void runsTheActionButIsSilentWhileInterfaceSoundsAreOff() {
    fixture.getInterfaceSounds().set(false);
    List<String> done = new ArrayList<>();

    sounds.click(() -> done.add("click"));
    sounds.toggle(() -> done.add("toggle"));
    sounds.dialogOpened();
    done.addAll(fixture.played());

    assertThat(done).containsExactly("click", "toggle");
  }

  @Test
  void isSilentWhileSoundIsOff() {
    fixture.getSound().set(false);

    sounds.click(() -> {});
    sounds.dialogOpened();

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void isSilentInTheClassicMode() {
    fixture.getSet().set(SoundSet.classic());

    sounds.click(() -> {});
    sounds.toggle(() -> {});
    sounds.dialogOpened();

    assertThat(fixture.played()).isEmpty();
  }
}
