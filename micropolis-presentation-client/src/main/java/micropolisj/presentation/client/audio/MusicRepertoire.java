package micropolisj.presentation.client.audio;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.ImmutableMap;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import micropolisj.presentation.client.maplook.light.DayPhase;

/**
 * The pieces of the city that ship with the game. A file is named {@code <class>-<phase>.mp3}, a
 * second piece {@code <class>-<phase>-2.mp3}. Which of them exist is asked for once, one by one,
 * because a JAR has no directory to list.
 */
final class MusicRepertoire {
  private static final List<String> CLASSES =
      List.of("village", "town", "city", "capital", "metropolis", "megalopolis");
  private static final List<String> VARIANTS = List.of("", "-2");

  private final Map<String, URL> files;

  /**
   * @param lookup the file of a piece by its name, empty if there is none
   */
  MusicRepertoire(Function<String, Optional<URL>> lookup) {
    ImmutableMap.Builder<String, URL> found = ImmutableMap.builder();
    for (int cityClass = 0; cityClass < CLASSES.size(); cityClass++) {
      for (DayPhase phase : DayPhase.values()) {
        for (String name : names(cityClass, phase)) {
          lookup.apply(name).ifPresent(file -> found.put(name, file));
        }
      }
    }
    files = found.build();
  }

  static MusicRepertoire ofGame() {
    return new MusicRepertoire(
        name -> Optional.ofNullable(MusicRepertoire.class.getResource("/music/" + name + ".mp3")));
  }

  /** The pieces of one class for one time of day that exist. */
  List<String> pieces(int cityClass, DayPhase phase) {
    return names(cityClass, phase).stream().filter(files::containsKey).toList();
  }

  URL fileOf(String piece) {
    return checkNotNull(files.get(piece), "No piece %s", piece);
  }

  private static List<String> names(int cityClass, DayPhase phase) {
    String base = CLASSES.get(cityClass) + "-" + phase.name().toLowerCase(Locale.ROOT);
    return VARIANTS.stream().map(variant -> base + variant).toList();
  }
}
