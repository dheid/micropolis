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
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class CityToolSoundsTest {
  private final List<URL> played = new ArrayList<>();

  private CitySounds sounds(boolean enabled, boolean toolSounds) {
    SoundOutput output =
        new SoundOutput() {
          @Override
          public void play(SoundCue cue) {
            played.add(cue.file());
          }

          @Override
          public void stopAll() {
            played.clear();
          }
        };
    return new CitySounds(
        output,
        new SoundChoices(() -> enabled, () -> toolSounds, () -> 80, SoundSet::classic),
        any -> true,
        new SoundStage(CityRect::new),
        new SoundRepeats(
            new SoundPacing(() -> 0), new SoundVariants(SoundSet::files, new Random(0))));
  }

  @Test
  void playsTheSoundOfTheSelectedTool() {
    sounds(/* enabled= */ true, /* toolSounds= */ true).playTool(MicropolisTool.FIRE);

    assertThat(played)
        .containsExactly(
            ToolSoundFiles.find(MicropolisTool.FIRE, SoundSet.classic()).orElseThrow());
  }

  @Test
  void isSilentForToolsWhenSoundsAreOff() {
    sounds(/* enabled= */ false, /* toolSounds= */ true).playTool(MicropolisTool.FIRE);

    assertThat(played).isEmpty();
  }

  @Test
  void isSilentForToolsWhenOnlyToolSoundsAreOff() {
    sounds(/* enabled= */ true, /* toolSounds= */ false).playTool(MicropolisTool.FIRE);

    assertThat(played).isEmpty();
  }

  @Test
  void keepsOtherSoundsWhenOnlyToolSoundsAreOff() {
    sounds(/* enabled= */ true, /* toolSounds= */ false)
        .play(Sound.MONSTER, new CityLocation(1, 1));

    assertThat(played).hasSize(1);
  }
}
