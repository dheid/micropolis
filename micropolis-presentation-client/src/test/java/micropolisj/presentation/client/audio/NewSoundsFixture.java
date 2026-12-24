package micropolisj.presentation.client.audio;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;
import lombok.Getter;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityRect;

/**
 * City sounds with made up files: the modern set has every sound, the reward in its four variants,
 * and the classic one has none; a modern city unless a test says otherwise.
 */
@Getter
class NewSoundsFixture {
  private static final int REWARD_STEPS = 4;

  private final List<SoundCue> cues = new ArrayList<>();
  private final AtomicReference<SoundSet> set = new AtomicReference<>(SoundSet.modern());
  private final AtomicBoolean enabled = new AtomicBoolean(true);
  private final AtomicLong clock = new AtomicLong();

  /** Sounds of the modern set whose file is left out. */
  private final Set<String> missing = new HashSet<>();

  private final CitySounds sounds =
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
          new SoundChoices(enabled::get, () -> true, () -> 80, set::get),
          any -> true,
          new SoundStage(() -> new CityRect(0, 0, 40, 30)),
          new SoundRepeats(
              new SoundPacing(clock::get), new SoundVariants(this::filesOf, new Random(0))));

  private List<URL> filesOf(SoundSet of, String name) {
    if (of.equals(SoundSet.classic()) || missing.contains(name)) {
      return List.of();
    }
    return "zone-grown".equals(name)
        ? IntStream.rangeClosed(1, REWARD_STEPS).mapToObj(n -> url(name + "-" + n)).toList()
        : List.of(url(name));
  }

  private static URL url(String name) {
    try {
      return URI.create("file:/" + name).toURL();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The names of the files that were played. */
  List<String> played() {
    return cues.stream().map(cue -> cue.file().getPath().substring(1)).toList();
  }
}
