package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** The music makes room for a musical signal, but only for one that is heard. */
class MusicalSignalsTest {
  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  @ParameterizedTest
  @CsvSource({"POP_10K_REACHED, PT2.5S", "SCENARIO_WON, PT4S", "SCENARIO_LOST, PT3.5S"})
  void lowersTheMusicForTheMusicalPartOfTheSignal(MicropolisMessage message, Duration part) {
    fixture.receive(message, 100);

    assertThat(fixture.getMusicLowered()).containsExactly(part);
  }

  @Test
  void isASignalToTheMixer() {
    fixture.receive(MicropolisMessage.POP_2K_REACHED, 100);

    assertThat(fixture.getCues())
        .singleElement()
        .matches(cue -> cue.family() == SoundFamily.SIGNAL);
  }

  @ParameterizedTest
  @EnumSource(names = {"GOAL_REACHED", "CRIME_SOLVED", "BLACKOUTS", "FIRE_REPORT"})
  void leavesTheMusicAloneAtOtherNews(MicropolisMessage message) {
    fixture.receive(message, 100);

    assertThat(fixture.getMusicLowered()).isEmpty();
  }

  @Test
  void leavesTheMusicAloneWhileTheSoundsAreOff() {
    fixture.getEnabled().set(false);

    fixture.receive(MicropolisMessage.POP_2K_REACHED, 100);

    assertThat(fixture.getMusicLowered()).isEmpty();
  }

  @Test
  void leavesTheMusicAloneAtVolumeZero() {
    fixture.getVolume().set(0);

    fixture.receive(MicropolisMessage.POP_2K_REACHED, 100);

    assertThat(fixture.getMusicLowered()).isEmpty();
  }

  @Test
  void leavesTheMusicAloneWithoutAFile() {
    MessageSoundsFixture withoutFiles = new MessageSoundsFixture((set, name) -> List.of());

    withoutFiles.receive(MicropolisMessage.POP_2K_REACHED, 100);

    assertThat(withoutFiles.getMusicLowered()).isEmpty();
  }

  @Test
  void leavesTheMusicAloneInTheClassicMode() {
    fixture.getSet().set(SoundSet.classic());

    fixture.receive(MicropolisMessage.SCENARIO_WON, 100);

    assertThat(fixture.getMusicLowered()).isEmpty();
  }

  @Test
  void lowersTheMusicOnceForTheSameNewsTwiceInAYear() {
    fixture.receive(MicropolisMessage.POP_2K_REACHED, 100);
    fixture.receive(MicropolisMessage.POP_2K_REACHED, 120);

    assertThat(fixture.getMusicLowered()).hasSize(1);
  }
}
