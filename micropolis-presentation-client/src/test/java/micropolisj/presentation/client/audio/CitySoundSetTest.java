package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The set of the played city decides which file a sound plays. */
class CitySoundSetTest {
  private final List<URL> played = new ArrayList<>();
  private final AtomicReference<SoundSet> set = new AtomicReference<>(SoundSet.classic());
  private final AtomicLong clock = new AtomicLong();
  private final CitySounds sounds =
      new CitySounds(
          new SoundOutput() {
            @Override
            public void play(SoundCue cue) {
              played.add(cue.file());
            }

            @Override
            public void stopAll() {
              played.clear();
            }
          },
          new SoundChoices(() -> true, () -> true, () -> 80, set::get),
          any -> true,
          new SoundStage(CityRect::new),
          new SoundRepeats(
              new SoundPacing(clock::get), new SoundVariants(SoundSet::files, new Random(0))));

  @Test
  void switchesTheSetOfTheSoundsWithoutARestart() {
    sounds.play(Sound.BUILD, new CityLocation(1, 1));
    set.set(SoundSet.modern());
    clock.addAndGet(1000);
    sounds.play(Sound.BUILD, new CityLocation(1, 1));

    assertThat(played)
        .extracting(URL::getPath)
        .satisfiesExactly(
            classic -> assertThat(classic).endsWith("/sounds/layzone.wav"),
            modern -> assertThat(modern).endsWith("/sounds/modern/layzone.wav"));
  }

  @Test
  void speaksTheToolWithTheFileOfTheSet() {
    set.set(SoundSet.modern());

    sounds.playTool(MicropolisTool.FIRE);

    assertThat(played)
        .singleElement()
        .extracting(URL::getPath)
        .asString()
        .endsWith("/sounds/modern/tool-fire.wav");
  }
}
