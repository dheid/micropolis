package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.Sound;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SoundFilesTest {

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "BULLDOZE")
  void shipsAFileForEveryAudibleSound(Sound sound) {
    assertThat(SoundFiles.find(sound, SoundSet.classic())).isPresent();
  }

  @Test
  void hasNoFileForTheSilentBulldozer() {
    assertThat(SoundFiles.find(Sound.BULLDOZE, SoundSet.classic())).isEmpty();
  }
}
