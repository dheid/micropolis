package micropolisj.presentation.client.mod;

import com.google.common.collect.ImmutableList;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads a mod folder: an unpacked mod file, a cloned repository or the folder a creator works in.
 * Only the manifest is opened, the other files are listed and checked against the limits.
 */
public final class ModFolderReader {

  private static final Logger LOG = LoggerFactory.getLogger(ModFolderReader.class);
  private static final String WHOLE_FOLDER = "";

  private ModFolderReader() {}

  /**
   * Reads the folder and collects all its problems; it takes a while, so not on the UI thread. A
   * folder without a manifest is not searched, because it may be anything.
   */
  public static ModReading<ModFolder> read(Path folder) {
    try {
      Path root = folder.toRealPath();
      if (!Files.exists(root.resolve(ModManifest.FILE_NAME), LinkOption.NOFOLLOW_LINKS)) {
        return failure(WHOLE_FOLDER, "mod.problem.manifest_missing");
      }
      ModFolderWalk walk = new ModFolderWalk(root);
      Files.walkFileTree(root, walk);
      return read(walk);
    } catch (IOException e) {
      LOG.warn("Cannot read the mod folder {}", folder, e);
      return failure(WHOLE_FOLDER, "mod.problem.folder_unreadable");
    }
  }

  private static ModReading<ModFolder> read(ModFolderWalk walk) {
    ModReading<ModManifest> manifest = readManifest(walk);
    List<ModProblem> problems =
        Stream.of(manifest.getProblems(), walk.getProblems())
            .flatMap(List::stream)
            .collect(ImmutableList.toImmutableList());
    if (problems.stream().anyMatch(ModProblem::isError)) {
      return ModReading.failure(problems);
    }
    return manifest
        .getValue()
        .map(checked -> ModReading.success(new ModFolder(checked, walk.getFiles()), problems))
        .orElseGet(() -> ModReading.failure(problems));
  }

  private static ModReading<ModManifest> readManifest(ModFolderWalk walk) {
    Path file = walk.getFiles().get(ModManifest.FILE_NAME);
    if (file == null) {
      // the walk says why, unless a folder or a file in other letters has the name
      return walk.getProblems().stream().anyMatch(ModProblem::isError)
          ? ModReading.failure(List.of())
          : failure(WHOLE_FOLDER, "mod.problem.manifest_missing");
    }
    try (InputStream content = Files.newInputStream(file)) {
      // the limit holds even if the file has grown since the walk
      return ModManifestReader.read(content.readNBytes(ModLimits.MAX_TEXT_FILE_BYTES));
    } catch (IOException e) {
      LOG.warn("Cannot read the manifest {}", file, e);
      return failure(ModManifest.FILE_NAME, "mod.problem.unreadable");
    }
  }

  private static <T> ModReading<T> failure(String file, String messageKey) {
    return ModReading.failure(List.of(ModProblem.error(file, ModProblem.NO_LINE, messageKey)));
  }
}
