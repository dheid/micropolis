package micropolisj.presentation.client.mod;

import com.google.common.collect.ImmutableList;
import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Something wrong with a mod, told so that its creator finds the place.
 *
 * @param file the path in the mod folder with {@code /} between the names, empty for the folder
 * @param line the line in the file, counted from 1, or {@link #NO_LINE}
 * @param messageKey the key of the message in the {@code GuiStrings}
 * @param arguments what the message names, in its order
 */
public record ModProblem(
    ModProblemSeverity severity, String file, int line, String messageKey, List<String> arguments) {

  /** The line of a problem that concerns the whole file. */
  public static final int NO_LINE = 0;

  public ModProblem {
    arguments = ImmutableList.copyOf(arguments);
  }

  static ModProblem error(String file, int line, String messageKey, String... arguments) {
    return new ModProblem(
        ModProblemSeverity.ERROR, file, line, messageKey, ImmutableList.copyOf(arguments));
  }

  static ModProblem warning(String file, int line, String messageKey, String... arguments) {
    return new ModProblem(
        ModProblemSeverity.WARNING, file, line, messageKey, ImmutableList.copyOf(arguments));
  }

  boolean isError() {
    return severity == ModProblemSeverity.ERROR;
  }

  /** The message for the player in the language of the bundle, without file and line. */
  public String getMessage(ResourceBundle strings) {
    String message = strings.getString(messageKey);
    // the bundles double apostrophes only in patterns
    return arguments.isEmpty() ? message : MessageFormat.format(message, arguments.toArray());
  }
}
