package micropolisj.presentation.client.ambience;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.audio.SoundSet;
import micropolisj.presentation.client.audio.SoundVariants;

/** The files of the ambience, which only the modern mode has; a missing one is silent. */
@RequiredArgsConstructor
final class AmbienceFiles {
  private static final String FOLDER = "ambience/";

  private final SoundVariants lookup;

  /** The file of a loop. */
  Optional<URL> loop(String name) {
    return variants(name).stream().findFirst();
  }

  /** The files that a single sound may be played with. */
  List<URL> variants(String name) {
    return lookup.files(SoundSet.modern(), FOLDER + name);
  }

  /** One of the files, never the same twice in a row. */
  URL choose(String name, List<URL> files) {
    return lookup.choose(FOLDER + name, files);
  }
}
