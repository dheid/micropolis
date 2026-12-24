package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The test resources hold three variants of the sound of the query tool. */
class CitySoundVariantsTest {
  private final List<String> played = new ArrayList<>();
  private final AtomicLong clock = new AtomicLong();
  private final CitySounds sounds =
      new CitySounds(
          new SoundOutput() {
            @Override
            public void play(SoundCue cue) {
              played.add(cue.file().toExternalForm());
            }

            @Override
            public void stopAll() {
              played.clear();
            }
          },
          new SoundChoices(() -> true, () -> true, () -> 80, SoundSet::modern),
          any -> true,
          new SoundStage(CityRect::new),
          new SoundRepeats(
              new SoundPacing(clock::get), new SoundVariants(SoundSet::files, new Random(1))));

  @Test
  void neverRepeatsTheFileThatWasPlayedBefore() {
    for (int i = 0; i < 3; i++) {
      clock.addAndGet(10_000);
      sounds.playTool(MicropolisTool.QUERY);
    }

    assertThat(played)
        .hasSize(3)
        .satisfies(files -> assertThat(files.get(1)).isNotIn(files.get(0), files.get(2)));
  }
}
