package micropolisj.presentation.client.mod;

import com.google.common.collect.ImmutableSortedMap;
import java.nio.file.Path;
import java.util.SortedMap;

/**
 * A mod folder whose manifest and files were checked.
 *
 * @param files where the files of the mod lie, by their path in the folder with {@code /} between
 *     the names, sorted so that every platform sees the same order
 */
public record ModFolder(ModManifest manifest, SortedMap<String, Path> files) {

  public ModFolder {
    files = ImmutableSortedMap.copyOfSorted(files);
  }
}
