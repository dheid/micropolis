package micropolisj.presentation.client.loop;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import lombok.Getter;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.audio.BudgetSounds;
import micropolisj.presentation.client.audio.CitySounds;
import micropolisj.presentation.client.audio.SoundChoices;
import micropolisj.presentation.client.audio.SoundPacing;
import micropolisj.presentation.client.audio.SoundRepeats;
import micropolisj.presentation.client.audio.SoundSet;
import micropolisj.presentation.client.audio.SoundStage;
import micropolisj.presentation.client.audio.SoundVariants;

/** A city whose budget is heard with a made up file of each sound. */
@Getter
class PlayedBudget {
  private final AtomicLong clock = new AtomicLong();
  private final City city = new City(new Random(1));
  private final List<SoundCue> cues = new ArrayList<>();
  private final BudgetSounds sounds =
      new BudgetSounds(
          new CitySounds(
              new SoundOutput() {
                @Override
                public void play(SoundCue cue) {
                  cues.add(cue);
                }

                @Override
                public void stopAll() {
                  cues.clear();
                }
              },
              new SoundChoices(() -> true, () -> true, () -> 80, SoundSet::modern),
              any -> true,
              new SoundStage(() -> new CityRect(0, 0, 40, 30)),
              new SoundRepeats(
                  new SoundPacing(() -> clock.addAndGet(60_000)),
                  new SoundVariants((set, name) -> madeUp(name), new Random(0)))),
          city::getBudget);

  private static List<URL> madeUp(String name) {
    try {
      return List.of(URI.create("file:/" + name).toURL());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
