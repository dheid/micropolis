package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.setting.GameMode;

/**
 * Where the files of the sounds come from: a folder below {@code /sounds/}, the classic set having
 * none. A set need not hold every sound, because the classic file stands in for each it lacks. A
 * short sound of a set of its own is a WAV file, a long one an MP3 file.
 */
public record SoundSet(String folder) {
  private static final String ROOT = "/sounds/";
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
   * The file of the sound {@code name}, or empty if neither this set nor the classic one holds it,
   * as for a sound that only the modern set has.
   */
  public Optional<URL> find(String name) {
    return candidates(name).stream()
        .flatMap(path -> Optional.ofNullable(SoundSet.class.getResource(path)).stream())
        .findFirst();
  }

  /** The resources that may hold the sound, the preferred one first. */
  private List<String> candidates(String name) {
    String classic = ROOT + name + ".wav";
    if (folder.isEmpty()) {
      return List.of(classic);
    }
    String own = ROOT + folder + name;
    return List.of(own + ".wav", own + ".mp3", classic);
  }
}
