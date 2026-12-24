package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;

/**
 * Lets the files of a sound take turns, so that a repeated action does not sound identical. The
 * same file is never chosen twice in a row.
 */
@RequiredArgsConstructor
public final class SoundVariants {
  /** Looks up the files of a sound, {@code SoundSet::files} in the game. */
  private final BiFunction<SoundSet, String, List<URL>> lookup;

  /** Of the front end, so that sounds never change what the simulation does. */
  private final RandomGenerator random;

  private final Map<SoundSet, Map<String, List<URL>>> found = new HashMap<>();

  // as text, because comparing URLs may ask the network
  private final Map<String, String> chosenLast = new HashMap<>();

  /** The files of the sound, looked up only the first time, as sounds are played often. */
  public List<URL> files(SoundSet set, String name) {
    return found
        .computeIfAbsent(set, any -> new HashMap<>())
        .computeIfAbsent(name, sound -> lookup.apply(set, sound));
  }

  /** One of the files, which must not be empty, other than the one chosen last for that name. */
  public URL choose(String name, List<URL> files) {
    String last = chosenLast.get(name);
    List<URL> others =
        files.size() == 1
            ? files
            : files.stream().filter(file -> !file.toExternalForm().equals(last)).toList();
    URL chosen = others.get(random.nextInt(others.size()));
    chosenLast.put(name, chosen.toExternalForm());
    return chosen;
  }
}
