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
import lombok.Getter;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityRect;

/**
 * The sounds of building with made up files, so that the tests do not depend on which files have
 * been made; a modern city unless a test says otherwise.
 */
@Getter
class BuildSoundsFixture {
  private final List<SoundCue> cues = new ArrayList<>();
  private final AtomicReference<SoundSet> set = new AtomicReference<>(SoundSet.modern());
  private final AtomicBoolean enabled = new AtomicBoolean(true);
  private final AtomicLong clock = new AtomicLong();

  /** The files there are, as folder and name. */
  private final Set<String> files =
      new HashSet<>(
          List.of(
              "layzone",
              "modern/layzone",
              "modern/build-road",
              "modern/build-rail",
              "modern/build-wire",
              "modern/build-zone",
              "modern/build-building",
              "modern/build-park",
              "modern/bulldoze",
              "modern/drag-tick"));

  private final BuildSounds building =
      new BuildSounds(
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
                  new SoundPacing(clock::get), new SoundVariants(this::filesOf, new Random(0)))));

  private List<URL> filesOf(SoundSet of, String name) {
    // as the real sets do: the classic file stands in for one that the modern set lacks
    String own = of.folder() + name;
    String file = files.contains(own) ? own : name;
    return files.contains(file) ? List.of(url(file)) : List.of();
  }

  private static URL url(String file) {
    try {
      return URI.create("file:/" + file).toURL();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The files that were played, as folder and name. */
  List<String> played() {
    return cues.stream().map(cue -> cue.file().getPath().substring(1)).toList();
  }
}
