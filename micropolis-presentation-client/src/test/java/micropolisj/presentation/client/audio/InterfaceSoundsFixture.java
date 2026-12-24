package micropolisj.presentation.client.audio;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import lombok.Getter;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityRect;

/** The sounds of the interface with made up files of the modern set. */
@Getter
class InterfaceSoundsFixture {
  private final AtomicLong clock = new AtomicLong();
  private final List<SoundCue> cues = new ArrayList<>();
  private final AtomicReference<SoundSet> set = new AtomicReference<>(SoundSet.modern());
  private final AtomicBoolean sound = new AtomicBoolean(true);
  private final AtomicBoolean interfaceSounds = new AtomicBoolean(true);
  private final AtomicInteger volume = new AtomicInteger(80);
  private final CitySounds city =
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
          new SoundChoices(sound::get, () -> true, volume::get, set::get),
          any -> true,
          new SoundStage(() -> new CityRect(0, 0, 40, 30)),
          new SoundRepeats(
              new SoundPacing(clock::get),
              new SoundVariants(MessageSoundsFixture::madeUp, new Random(0))));
  private final InterfaceSounds sounds =
      new InterfaceSounds(city, interfaceSounds::get, clock::get);

  /** Lets so much time pass that any sound may be heard again. */
  void later() {
    clock.addAndGet(1_000);
  }

  /** The files that were played, as folder and name. */
  List<String> played() {
    return cues.stream().map(cue -> cue.file().getPath().substring(1)).toList();
  }
}
