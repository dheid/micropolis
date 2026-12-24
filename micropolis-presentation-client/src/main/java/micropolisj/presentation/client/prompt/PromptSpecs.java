package micropolisj.presentation.client.prompt;

import java.text.MessageFormat;
import java.util.ArrayList;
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

  public PromptSpec disaster(Disaster disaster) {
    return confirmation(
        strings.getString("menu.disasters." + disaster.name()),
        strings.getString("disaster." + disaster.name() + ".query"),
        strings.getString("disaster." + disaster.name() + ".start"));
  }

  public PromptSpec demolition(DemolitionWarning warning) {
    return confirmation(
        strings.getString(warning.landmark() ? "demolish.landmark.title" : "demolish.title"),
        demolitionQuestion(warning),
        strings.getString("demolish.confirm"));
  }

  /** The sentences that apply, joined as the language joins sentences. */
  private String demolitionQuestion(DemolitionWarning warning) {
    List<String> sentences = new ArrayList<>();
    sentences.add(
        strings.getString(warning.landmark() ? "demolish.landmark.question" : "demolish.question"));
    if (warning.zonesLosingPower() > 0) {
      sentences.add(
          MessageFormat.format(strings.getString("demolish.power"), warning.zonesLosingPower()));
    }
    if (warning.landmark()) {
      sentences.add(strings.getString("demolish.landmark.again"));
    } else if (!warning.undoable()) {
      sentences.add(strings.getString("demolish.final"));
    }
    String join = strings.getString("demolish.sentences");
    return sentences.stream()
        .reduce((first, second) -> MessageFormat.format(join, first, second))
        .orElseThrow();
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
  PromptSpec confirmation(String title, String question, String action) {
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
