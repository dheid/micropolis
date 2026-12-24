package micropolisj.presentation.client.mod;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.io.Files;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lists the files of a mod folder without opening one and without leaving the folder. It ends at
 * the limits of the whole mod, so that a wrongly chosen folder costs little.
 */
@RequiredArgsConstructor
final class ModFolderWalk extends SimpleFileVisitor<Path> {

  private static final Logger LOG = LoggerFactory.getLogger(ModFolderWalk.class);
  private static final Set<String> SMALL_TYPES = ImmutableSet.of("json", "lua");
  private static final Set<String> OTHER_TYPES =
      ImmutableSet.of("png", "wav", "mp3", "properties", "cty", "md", "txt");

  /** The real path, so that the target of a link can be compared with it. */
  private final Path root;

  private final SortedMap<String, Path> files = new TreeMap<>();
  private final List<ModProblem> problems = new ArrayList<>();
  private int visited;
  private long bytes;

  SortedMap<String, Path> getFiles() {
    return ImmutableSortedMap.copyOfSorted(files);
  }

  List<ModProblem> getProblems() {
    return ImmutableList.copyOf(problems);
  }

  @Override
  public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
    if (folder.equals(root)) {
      return FileVisitResult.CONTINUE;
    }
    if (isHidden(folder)) {
      return FileVisitResult.SKIP_SUBTREE;
    }
    if (attributes.isOther()) { // a junction of Windows, which leads elsewhere like a link
      report(folder, "mod.problem.link");
      return FileVisitResult.SKIP_SUBTREE;
    }
    return count(0);
  }

  @Override
  public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
    if (!attributes.isSymbolicLink()) {
      return add(file, file, attributes);
    }
    try {
      Path target = file.toRealPath();
      if (target.startsWith(root)) {
        BasicFileAttributes targetAttributes =
            java.nio.file.Files.readAttributes(
                target, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        if (targetAttributes.isRegularFile()) {
          return add(file, target, targetAttributes);
        }
      }
    } catch (IOException e) {
      LOG.debug("The link {} leads nowhere", file, e);
    }
    report(file, "mod.problem.link");
    return count(0);
  }

  @Override
  public FileVisitResult visitFileFailed(Path file, IOException failure) {
    if (!isHidden(file)) {
      report(file, "mod.problem.unreadable");
    }
    return FileVisitResult.CONTINUE;
  }

  @Override
  public FileVisitResult postVisitDirectory(Path folder, @Nullable IOException failure) {
    if (failure != null) {
      report(folder, "mod.problem.unreadable");
    }
    return FileVisitResult.CONTINUE;
  }

  private FileVisitResult add(Path file, Path target, BasicFileAttributes attributes) {
    String type = Files.getFileExtension(file.toString()).toLowerCase(Locale.ROOT);
    boolean isSmallType = SMALL_TYPES.contains(type);
    boolean isKnownType = isSmallType || OTHER_TYPES.contains(type);
    if (isSmallType && attributes.size() > ModLimits.MAX_TEXT_FILE_BYTES) {
      report(
          file, "mod.problem.file_too_large", ModLimits.inMebibytes(ModLimits.MAX_TEXT_FILE_BYTES));
    } else if (isKnownType && attributes.isRegularFile()) {
      files.put(pathInMod(file), target);
    } else {
      problems.add(
          ModProblem.warning(pathInMod(file), ModProblem.NO_LINE, "mod.problem.file_type"));
    }
    return count(attributes.size());
  }

  /** Ends the walk with a problem once the mod is over a limit. */
  private FileVisitResult count(long size) {
    visited++;
    if (visited > ModLimits.MAX_FILES) {
      report(root, "mod.problem.too_many_files", Integer.toString(ModLimits.MAX_FILES));
      return FileVisitResult.TERMINATE;
    }
    if (size > ModLimits.MAX_MOD_BYTES - bytes) {
      report(root, "mod.problem.mod_too_large", ModLimits.inMebibytes(ModLimits.MAX_MOD_BYTES));
      return FileVisitResult.TERMINATE;
    }
    bytes += size;
    return FileVisitResult.CONTINUE;
  }

  private void report(Path path, String messageKey, String... arguments) {
    problems.add(ModProblem.error(pathInMod(path), ModProblem.NO_LINE, messageKey, arguments));
  }

  private boolean isHidden(Path path) {
    return !path.equals(root) && path.getName(path.getNameCount() - 1).toString().startsWith(".");
  }

  private String pathInMod(Path path) {
    return root.relativize(path).toString().replace(root.getFileSystem().getSeparator(), "/");
  }
}
