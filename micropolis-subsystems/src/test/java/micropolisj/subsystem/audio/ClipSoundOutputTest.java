package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThatCode;

import java.net.URL;
import org.junit.jupiter.api.Test;

/** The sound output never stops the game, whatever the sound system says. */
class ClipSoundOutputTest {
  private final ClipSoundOutput output = new ClipSoundOutput();

  @Test
  void stopsWhenNothingPlays() {
    assertThatCode(output::stopAll).doesNotThrowAnyException();
  }

  @Test
  void reportsAFileThatIsNoSoundInsteadOfFailing() {
    URL notASound = ClipSoundOutputTest.class.getResource("/strings/SwingStrings_hi.properties");

    assertThatCode(() -> output.play(notASound)).doesNotThrowAnyException();
  }
}
