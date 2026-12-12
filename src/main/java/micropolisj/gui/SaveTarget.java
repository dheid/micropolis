package micropolisj.gui;

import java.io.File;
import java.util.Optional;
import java.util.function.Predicate;

/** Where "Save City as" writes to, so that no city is replaced without consent. */
final class SaveTarget {

  private static final String SUFFIX = ".cty";

  private SaveTarget() {}

  /**
   * Adds the city suffix to the chosen file and asks before an existing file is replaced; empty if
   * the player declines.
   */
  static Optional<File> of(File chosen, Predicate<File> mayReplace) {
    // the check comes after the suffix: the chooser only confirms what the player typed
    File target = chosen.getName().endsWith(SUFFIX) ? chosen : new File(chosen.getPath() + SUFFIX);
    return !target.exists() || mayReplace.test(target) ? Optional.of(target) : Optional.empty();
  }
}
