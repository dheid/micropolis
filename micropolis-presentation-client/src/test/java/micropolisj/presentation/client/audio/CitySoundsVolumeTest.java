package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** How loud the sounds are asked to be played. */
class CitySoundsVolumeTest {
  private final List<SoundCue> played = new ArrayList<>();
  private final CityLocation location = new CityLocation(1, 1);

  private CitySounds sounds(boolean enabled, int volume) {
    SoundOutput output =
        new SoundOutput() {
          @Override
          public void play(SoundCue cue) {
            played.add(cue);
          }

          @Override
          public void stopAll() {
            played.clear();
          }
        };
    return new CitySounds(
        output,
        new SoundChoices(() -> enabled, () -> true, () -> volume, SoundSet::classic),
        any -> true,
        new SoundStage(CityRect::new),
        new SoundRepeats(
            new SoundPacing(() -> 0), new SoundVariants(SoundSet::files, new Random(0))));
  }

  // a linear gain, so that 80 is about 2 dB below the file as recorded
  @Test
  void playsASoundAtTheLoudnessOfTheVolume() {
    sounds(/* enabled= */ true, 80).play(Sound.BUILD, location);

    assertThat(played.getFirst().level()).isCloseTo(0.8f, within(1e-6f));
  }

  @Test
  void playsTheNameOfAToolAtTheSameLoudness() {
    sounds(/* enabled= */ true, 50).playTool(MicropolisTool.BULLDOZER);

    assertThat(played.getFirst().level()).isCloseTo(0.5f, within(1e-6f));
  }

  @Test
  void letsTheBuildingSoundBeHeardAtAVolumeThatIsNotSavedYet() {
    sounds(/* enabled= */ false, 80).playSample(100);

    assertThat(played)
        .containsExactly(
            new SoundCue(
                SoundFiles.find(Sound.BUILD, SoundSet.classic()).orElseThrow(),
                SoundFiles.named(Sound.BUILD).orElseThrow().family(),
                1));
  }

  @Test
  void letsTheSampleBeHeardEveryTimeItIsAskedFor() {
    CitySounds sounds = sounds(/* enabled= */ true, 80);
    sounds.playSample(70);
    sounds.playSample(71);

    assertThat(played).hasSize(2);
  }
}
