package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * The audio files that play when the player selects a tool, as in {@code EditorPalletSounds} of the
 * original.
 */
final class ToolSoundFiles {

  private static final String PARK_SOUND = "park";
  private static final Map<MicropolisTool, String> NAMES = new EnumMap<>(MicropolisTool.class);

  static {
    NAMES.put(MicropolisTool.RESIDENTIAL, "res");
    NAMES.put(MicropolisTool.COMMERCIAL, "com");
    NAMES.put(MicropolisTool.INDUSTRIAL, "ind");
    NAMES.put(MicropolisTool.FIRE, "fire");
    NAMES.put(MicropolisTool.QUERY, "query");
    NAMES.put(MicropolisTool.POLICE, "police");
    NAMES.put(MicropolisTool.WIRE, "wire");
    NAMES.put(MicropolisTool.BULLDOZER, "bulldozer");
    NAMES.put(MicropolisTool.RAIL, "rail");
    NAMES.put(MicropolisTool.ROADS, "road");
    NAMES.put(MicropolisTool.WIDE_ROADS, "road");
    NAMES.put(MicropolisTool.STADIUM, "stadium");
    NAMES.put(MicropolisTool.PARK, PARK_SOUND);
    NAMES.put(MicropolisTool.SEAPORT, "seaport");
    NAMES.put(MicropolisTool.POWERPLANT, "coal");
    NAMES.put(MicropolisTool.NUCLEAR, "nuclear");
    NAMES.put(MicropolisTool.WIND, "wire");
    NAMES.put(MicropolisTool.SOLAR, "wire");
    NAMES.put(MicropolisTool.MUSEUM, PARK_SOUND);
    NAMES.put(MicropolisTool.CITY_HALL, PARK_SOUND);
    NAMES.put(MicropolisTool.LANDMARK, PARK_SOUND);
    NAMES.put(MicropolisTool.TRAIN_STATION, "rail");
    NAMES.put(MicropolisTool.STAGE, PARK_SOUND);
    NAMES.put(MicropolisTool.LARGE_PARK, PARK_SOUND);
    NAMES.put(MicropolisTool.AIRPORT, "airport");
    NAMES.put(MicropolisTool.CHALK, "chalk");
    NAMES.put(MicropolisTool.ERASER, "eraser");
  }

  private ToolSoundFiles() {}

  /** The sound that selecting the tool plays, or empty if that is silent. */
  static Optional<NamedSound> named(MicropolisTool tool) {
    return Optional.ofNullable(NAMES.get(tool))
        .map(name -> new NamedSound("tool-" + name, SoundFamily.INTERFACE));
  }

  /** The file of the tool, or empty if selecting it is silent. */
  static Optional<URL> find(MicropolisTool tool, SoundSet set) {
    return named(tool).flatMap(named -> set.find(named.name()));
  }
}
