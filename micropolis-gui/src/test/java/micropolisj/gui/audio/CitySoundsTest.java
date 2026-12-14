package micropolisj.gui.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import org.junit.jupiter.api.Test;

class CitySoundsTest {
  private final List<URL> played = new ArrayList<>();
  private final CityLocation location = new CityLocation(1, 1);

  private CitySounds sounds(boolean enabled, boolean onScreen) {
    return new CitySounds(played::add, () -> enabled, any -> onScreen);
  }

  @Test
  void playsTheFileOfTheSound() {
    sounds(/* enabled= */ true, /* onScreen= */ true).play(Sound.BUILD, location);

    assertThat(played).containsExactly(SoundFiles.find(Sound.BUILD).orElseThrow());
  }

  @Test
  void isSilentWhenSoundsAreOff() {
    sounds(/* enabled= */ false, /* onScreen= */ true).play(Sound.BUILD, location);

    assertThat(played).isEmpty();
  }

  @Test
  void dropsFogHornsOffScreen() {
    sounds(/* enabled= */ true, /* onScreen= */ false).play(Sound.HONKHONK_LOW, location);

    assertThat(played).isEmpty();
  }

  @Test
  void playsOtherSoundsOffScreen() {
    sounds(/* enabled= */ true, /* onScreen= */ false).play(Sound.UHUH, location);

    assertThat(played).hasSize(1);
  }
}
