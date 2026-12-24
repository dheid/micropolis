package micropolisj.presentation.client.mod;

import com.google.common.collect.ImmutableList;
import java.util.List;

/**
 * What a mod says about itself in {@code mod.json}, checked.
 *
 * @param version a semantic version such as {@code 1.2.0}
 * @param license an SPDX license identifier such as {@code CC-BY-4.0}
 * @param homepage a text to show, empty if there is none; the game never connects to it
 * @param gameVersion the versions of the game the mod runs with, as a range such as {@code >=3.11}
 * @param loadAfter mods that come first if they are active, although this mod does not need them
 */
public record ModManifest(
    int formatVersion,
    ModId id,
    LocalizedText name,
    String version,
    List<String> authors,
    String license,
    LocalizedText description,
    String homepage,
    String gameVersion,
    List<ModRelation> dependencies,
    List<ModRelation> conflicts,
    List<ModId> loadAfter) {

  /** The name of the manifest in the mod folder. */
  public static final String FILE_NAME = "mod.json";

  /** The only version of the format so far; a change that older games cannot read raises it. */
  public static final int FORMAT_VERSION = 1;

  /** The range of a manifest that names none. */
  public static final String ANY_VERSION = "*";

  public ModManifest {
    authors = ImmutableList.copyOf(authors);
    dependencies = ImmutableList.copyOf(dependencies);
    conflicts = ImmutableList.copyOf(conflicts);
    loadAfter = ImmutableList.copyOf(loadAfter);
  }
}
