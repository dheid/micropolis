package micropolisj.presentation.client.audio;

import static micropolisj.gameplay.event.MicropolisMessage.HIGH_CRIME;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

/** How the news are played. */
class MessageSoundsModeTest {
  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  @Test
  void comesFromTheMiddle() {
    fixture.receive(HIGH_CRIME, 100);

    assertThat(fixture.getCues())
        .singleElement()
        .matches(cue -> cue.placement().equals(SoundPlacement.CENTRED));
  }

  @Test
  void isAWarningToTheMixer() {
    fixture.receive(HIGH_CRIME, 100);

    assertThat(fixture.getCues())
        .singleElement()
        .matches(cue -> cue.family() == SoundFamily.WARNING);
  }

  @Test
  void isSilentWhileTheSoundsAreOff() {
    fixture.getEnabled().set(false);

    fixture.receive(HIGH_CRIME, 100);

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void theClassicModeHearsNothingNewFromTheRealFiles() {
    MessageSoundsFixture real = new MessageSoundsFixture(SoundSet::files);
    real.getSet().set(SoundSet.classic());

    for (MicropolisMessage message : MicropolisMessage.values()) {
      real.receive(message, 100);
    }

    assertThat(real.played()).isEmpty();
  }
}
