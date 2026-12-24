package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.Sound;
import org.junit.jupiter.api.Test;

class CitySoundsTest {
  private final List<URL> played = new ArrayList<>();
  private final CityLocation location = new CityLocation(1, 1);

  private SoundOutput output() {
    return new SoundOutput() {
      @Override
      public void play(SoundCue cue) {
        played.add(cue.file());
      }

      @Override
      public void stopAll() {
        played.clear();
      }
    };
  }

  private CitySounds sounds(boolean enabled, boolean onScreen) {
    return new CitySounds(
        output(),
        new SoundChoices(() -> enabled, () -> true, () -> 80, SoundSet::classic),
        any -> onScreen,
        new SoundStage(CityRect::new),
        new SoundRepeats(
            new SoundPacing(() -> 0), new SoundVariants(SoundSet::files, new Random(0))));
  }

  @Test
  void playsTheFileOfTheSound() {
    sounds(/* enabled= */ true, /* onScreen= */ true).play(Sound.BUILD, location);

    assertThat(played)
        .containsExactly(SoundFiles.find(Sound.BUILD, SoundSet.classic()).orElseThrow());
  }

  @Test
  void stopsThePlayingSounds() {
    CitySounds sounds = sounds(/* enabled= */ true, /* onScreen= */ true);
    sounds.play(Sound.BUILD, location);
    sounds.stopAll();

    assertThat(played).isEmpty();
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

  @Test
  void playsTheSameSoundOnceWhenItIsAskedForTwiceAtOnce() {
    CitySounds sounds = sounds(/* enabled= */ true, /* onScreen= */ true);
    sounds.play(Sound.BUILD, location);
    sounds.play(Sound.BUILD, location);

    assertThat(played).hasSize(1);
  }
}
