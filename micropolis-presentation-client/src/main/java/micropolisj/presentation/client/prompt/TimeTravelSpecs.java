package micropolisj.presentation.client.prompt;

import java.text.MessageFormat;
import java.util.ResourceBundle;
import lombok.RequiredArgsConstructor;

/** The prompt before the game goes back in time. */
@RequiredArgsConstructor
final class TimeTravelSpecs {
  private final PromptSpecs specs;
  private final ResourceBundle strings;

  /** Cancel is the default, because going back changes the whole city at once. */
  PromptSpec restore() {
    return specs.confirmation(
        strings.getString("timetravel.title"),
        strings.getString("timetravel.query"),
        strings.getString("timetravel.confirm"));
  }

  PromptSpec discard(String branchName) {
    return specs.confirmation(
        strings.getString("timetravel.title"),
        MessageFormat.format(strings.getString("timetravel.discard_query"), branchName),
        strings.getString("timetravel.discard_confirm"));
  }
}
