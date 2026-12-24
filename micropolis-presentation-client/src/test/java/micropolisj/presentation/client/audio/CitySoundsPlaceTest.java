package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.Sound;
import org.junit.jupiter.api.Test;

/** Where the sounds of the city are asked to be heard from. */
class CitySoundsPlaceTest {
  private final List<SoundCue> played = new ArrayList<>();
  private final CityRect view = new CityRect(0, 0, 20, 10);

  private final CitySounds sounds =
      new CitySounds(
          new SoundOutput() {
            @Override
            public void play(SoundCue cue) {
              played.add(cue);
            }

            @Override
            public void stopAll() {
              played.clear();
            }
          },
          new SoundChoices(() -> true, () -> true, () -> 80, SoundSet::modern),
          any -> true,
          new SoundStage(() -> view),
          new SoundRepeats(
              new SoundPacing(() -> 0), new SoundVariants(SoundSet::files, new Random(0))));

  @Test
  void playsASoundFromItsPlace() {
    sounds.play(Sound.EXPLOSION_LOW, new CityLocation(0, 5));

    assertThat(played.getFirst().placement().pan()).isNegative();
  }

  @Test
  void looksAtTheViewWhenTheSoundIsDue() {
    view.setX(100);
    sounds.play(Sound.EXPLOSION_LOW, new CityLocation(100, 5));

    assertThat(played.getFirst().placement().level()).isEqualTo(1);
  }

  @Test
  void letsASoundNearbyBeHeardRightAfterOneThatWasTooFarAway() {
    sounds.play(Sound.BUILD, new CityLocation(110, 5));
    sounds.play(Sound.BUILD, new CityLocation(5, 5));

    assertThat(played).hasSize(1).allMatch(cue -> cue.placement().level() == 1);
  }

  @Test
  void centresTheSampleOfTheVolume() {
    sounds.playSample(50);

    assertThat(played.getFirst().placement()).isEqualTo(SoundPlacement.CENTRED);
  }
}
