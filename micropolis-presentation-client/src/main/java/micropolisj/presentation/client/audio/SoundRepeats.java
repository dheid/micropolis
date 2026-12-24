package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

/**
 * What happens when a sound is asked for again and again: it is paced, and it takes another of its
 * files.
 */
@RequiredArgsConstructor
public final class SoundRepeats {
  private final SoundPacing pacing;
  private final SoundVariants variants;

  /** The file to play now, or empty if the sound has none or was played just before. */
  Optional<URL> fileToPlay(NamedSound sound, SoundSet set) {
    List<URL> files = variants.files(set, sound.name());
    // only a sound that is heard takes a turn
    if (files.isEmpty() || !pacing.letsThrough(sound)) {
      return Optional.empty();
    }
    return Optional.of(variants.choose(sound.name(), files));
  }

  /**
   * The file for that step of a sound whose variants are steps, such as the notes of a chord, or
   * the last one beyond them; empty if the sound has none or was played just before.
   */
  Optional<URL> fileOfStep(NamedSound sound, SoundSet set, int step) {
    List<URL> files = variants.files(set, sound.name());
    if (files.isEmpty() || !pacing.letsThrough(sound)) {
      return Optional.empty();
    }
    return Optional.of(files.get(Math.min(step, files.size() - 1)));
  }

  /** Whether the sound can be played with that set at all. */
  boolean hasFile(NamedSound sound, SoundSet set) {
    return !variants.files(set, sound.name()).isEmpty();
  }

  /** A file of the sound to listen to, however soon after the last one. */
  Optional<URL> sample(NamedSound sound, SoundSet set) {
    List<URL> files = variants.files(set, sound.name());
    return files.isEmpty() ? Optional.empty() : Optional.of(variants.choose(sound.name(), files));
  }
}
