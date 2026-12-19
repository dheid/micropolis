package micropolisj.presentation.client.prompt;

import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.Disaster;

/** The prompts of the game as {@link PromptSpec}s, with the texts of one locale. */
@RequiredArgsConstructor
public final class PromptSpecs {

  private static final String CLOSE = "main.error_close";

  private final ResourceBundle strings;

  public PromptSpec plainError(String message) {
    return new PromptSpec(
        strings.getString("main.error_caption"),
        message,
        "",
        List.of(strings.getString(CLOSE)),
        0,
        0,
        PromptKind.ERROR,
        PromptSpec.NONE);
  }

  /** A message with a title and a Close button, for what the player only reads. */
  public PromptSpec information(String title, String text) {
    return new PromptSpec(
        title,
        text,
        "",
        List.of(strings.getString(CLOSE)),
        0,
        0,
        PromptKind.INFORMATION,
        PromptSpec.NONE);
  }

  /**
   * Quit, Report and Close; Close is the default and Escape chooses it. Quitting loses what is
   * unsaved.
   */
  public PromptSpec unexpectedError(String message, String details) {
    return new PromptSpec(
        strings.getString("main.error_unexpected"),
        message,
        details,
        List.of(
            strings.getString("main.error_shutdown"),
            strings.getString("main.error_report"),
            strings.getString(CLOSE)),
        2,
        2,
        PromptKind.ERROR,
        0);
  }

  /** Don't Save, Cancel and Save; Save is the default and closing cancels, so nothing is lost. */
  public PromptSpec saveChanges() {
    return new PromptSpec(
        strings.getString("PRODUCT"),
        strings.getString("main.save_query"),
        "",
        List.of(
            strings.getString("main.dont_save"),
            strings.getString("main.cancel"),
            strings.getString("main.save")),
        2,
        1,
        PromptKind.QUESTION,
        0);
  }

  public PromptSpec replaceCity(String fileName) {
    return confirmation(
        strings.getString("main.replace_title"),
        MessageFormat.format(strings.getString("main.replace_query"), fileName),
        strings.getString("main.replace"));
  }

  /** Open Release Page and Close; opening is the default and harmless. */
  public PromptSpec newRelease(String version) {
    return new PromptSpec(
        strings.getString("menu.help.updates"),
        MessageFormat.format(strings.getString("update.newer"), version),
        "",
        List.of(strings.getString("update.open"), strings.getString(CLOSE)),
        0,
        1,
        PromptKind.INFORMATION,
        PromptSpec.NONE);
  }

  public PromptSpec disaster(Disaster disaster) {
    return confirmation(
        strings.getString("menu.disasters." + disaster.name()),
        strings.getString("disaster." + disaster.name() + ".query"),
        strings.getString("disaster." + disaster.name() + ".start"));
  }

  public PromptSpec demolition() {
    return confirmation(
        strings.getString("demolish.title"),
        strings.getString("demolish.query"),
        strings.getString("demolish.confirm"));
  }

  public PromptSpec shutdown() {
    return confirmation(
        strings.getString("main.error_unexpected"),
        strings.getString("error.shutdown_query"),
        strings.getString("main.error_shutdown"));
  }

  /**
   * The action first and Cancel last; Cancel is the default, because the action destroys, which its
   * button shows.
   */
  private PromptSpec confirmation(String title, String question, String action) {
    return new PromptSpec(
        title,
        question,
        "",
        List.of(action, strings.getString("main.cancel")),
        1,
        1,
        PromptKind.WARNING,
        0);
  }
}
