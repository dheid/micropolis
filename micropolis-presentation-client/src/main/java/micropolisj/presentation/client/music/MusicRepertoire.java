package micropolisj.presentation.client.music;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.ImmutableMap;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.maplook.light.DayPhase;

/**
 * The pieces that ship with the game: {@code start.mp3} for the start dialog, {@code classic-1.mp3}
 * to {@code classic-3.mp3} for the classic mode and those of the modern mode, named {@code
 * <class>-<phase>.mp3}, a second one {@code <class>-<phase>-2.mp3}, and those of the disasters.
 * Which of them exist is asked for once, one by one, because a JAR has no directory to list.
 */
final class MusicRepertoire {
  /** The start music: it greets the player and makes room when a game begins. */
  static final String START = "start";

  private static final List<String> CLASSIC = List.of("classic-1", "classic-2", "classic-3");
  private static final List<String> CLASSES =
      List.of("village", "town", "city", "capital", "metropolis", "megalopolis");
  private static final String FIRE = "disaster-fire";
  private static final String NATURE = "disaster-nature";

  /** The disasters that have music. */
  private static final Map<Disaster, String> DISASTERS =
      Map.of(
          Disaster.FIRE, FIRE,
          Disaster.MELTDOWN, FIRE,
          Disaster.FLOOD, NATURE,
          Disaster.TORNADO, NATURE,
          Disaster.EARTHQUAKE, NATURE,
          Disaster.MONSTER, "disaster-monster");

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
    lookup.apply(START).ifPresent(file -> found.put(START, file));
    for (String name : CLASSIC) {
      lookup.apply(name).ifPresent(file -> found.put(name, file));
    }
    for (String name : Set.copyOf(DISASTERS.values())) {
      lookup.apply(name).ifPresent(file -> found.put(name, file));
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

  /** The piece of the start dialog, or none if it is missing. */
  List<String> startPieces() {
    return files.containsKey(START) ? List.of(START) : List.of();
  }

  /** The pieces of the classic mode that exist, in the order they play in. */
  List<String> classicPieces() {
    return CLASSIC.stream().filter(files::containsKey).toList();
  }

  /** The music of a disaster, or none if it is missing or the disaster has none. */
  Optional<URL> disasterFile(Disaster disaster) {
    return Optional.ofNullable(DISASTERS.get(disaster)).map(files::get);
  }

  /** Where a piece of the program belongs. */
  static Soundtrack soundtrackOf(String piece) {
    if (START.equals(piece)) {
      return Soundtrack.START;
    }
    return CLASSIC.contains(piece) ? Soundtrack.CLASSIC : Soundtrack.MODERN;
  }

  URL fileOf(String piece) {
    return checkNotNull(files.get(piece), "No piece %s", piece);
  }

  private static List<String> names(int cityClass, DayPhase phase) {
    String base = CLASSES.get(cityClass) + "-" + phase.name().toLowerCase(Locale.ROOT);
    return VARIANTS.stream().map(variant -> base + variant).toList();
  }
}
