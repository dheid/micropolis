package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The test resources hold stand-ins for files of the modern set. */
class SoundSetTest {

  private static String found(SoundSet set, String name) {
    return set.find(name).orElseThrow().getPath();
  }

  @Test
  void playsTheModernFileInsteadOfTheClassicOne() {
    assertThat(found(SoundSet.modern(), "layzone")).endsWith("/sounds/modern/layzone.wav");
  }

  @Test
  void takesAModernMp3BeforeTheClassicFile() {
    assertThat(found(SoundSet.modern(), "siren")).endsWith("/sounds/modern/siren.mp3");
  }

  @Test
  void takesTheModernWavBeforeTheModernMp3() {
    assertThat(found(SoundSet.modern(), "test-both")).endsWith("/sounds/modern/test-both.wav");
  }

  @Test
  void fallsBackToTheClassicFile() {
    assertThat(found(SoundSet.modern(), "bop")).endsWith("/sounds/bop.wav");
  }

  @Test
  void keepsTheClassicFileInTheClassicSet() {
    assertThat(found(SoundSet.classic(), "layzone")).endsWith("/sounds/layzone.wav");
  }

  @Test
  void isSilentInTheClassicSetForAModernOnlySound() {
    assertThat(SoundSet.classic().find("test-long")).isEmpty();
  }

  @Test
  void isSilentForASoundWithoutAFile() {
    assertThat(SoundSet.modern().find("test-missing")).isEmpty();
  }
}
