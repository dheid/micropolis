package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.setting.GameMode;

/**
 * Where the files of the sounds come from: a folder below {@code /sounds/}, the classic set having
 * none. A set need not hold every sound, because the classic file stands in for each it lacks. A
 * short sound of a set of its own is a WAV file, a long one an MP3 file.
 */
public record SoundSet(String folder) {
  private static final String ROOT = "/sounds/";
  private static final int MAX_VARIANTS = 5;
  private static final SoundSet CLASSIC = new SoundSet("");
  private static final SoundSet MODERN = new SoundSet("modern/");

  /** The sounds of the original game. */
  public static SoundSet classic() {
    return CLASSIC;
  }

  /** The sounds of the modern mode. */
  public static SoundSet modern() {
    return MODERN;
  }

  /** The set that the mode of a city plays. */
  public static SoundSet forCity(CityOptions options) {
    return options.mode() == GameMode.MODERN ? MODERN : CLASSIC;
  }

  /**
   * The first of the {@link #files} of the sound {@code name}, or empty if neither this set nor the
   * classic one holds it, as for a sound that only the modern set has.
   */
  public Optional<URL> find(String name) {
    return files(name).stream().findFirst();
  }

  /**
   * The files that the sound {@code name} may be played with. A set of its own may hold numbered
   * variants {@code <name>-1} to {@code <name>-5} next to or instead of {@code <name>}; without any
   * file of its own the classic one stands in.
   */
  public List<URL> files(String name) {
    if (!folder.isEmpty()) {
      List<URL> own =
          Stream.concat(
                  Stream.of(name),
                  IntStream.rangeClosed(1, MAX_VARIANTS).mapToObj(number -> name + "-" + number))
              .flatMap(file -> own(file).stream())
              .toList();
      if (!own.isEmpty()) {
        return own;
      }
    }
    return resource(ROOT + name + ".wav").stream().toList();
  }

  private Optional<URL> own(String file) {
    String path = ROOT + folder + file;
    return resource(path + ".wav").or(() -> resource(path + ".mp3"));
  }

  private static Optional<URL> resource(String path) {
    return Optional.ofNullable(SoundSet.class.getResource(path));
  }
}
