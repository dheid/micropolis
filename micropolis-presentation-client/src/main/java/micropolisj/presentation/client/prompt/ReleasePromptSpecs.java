package micropolisj.presentation.client.prompt;

import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;
import lombok.RequiredArgsConstructor;

/** The texts and buttons of the questions about newer releases of the game. */
@RequiredArgsConstructor
public final class ReleasePromptSpecs {
  private static final String CLOSE = "main.error_close";

  private final ResourceBundle strings;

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

  /** Allow and Not Now, with Not Now as the default, because the check needs the opt-in. */
  public PromptSpec updateConsent() {
    return new PromptSpec(
        strings.getString("update.consent_title"),
        strings.getString("update.consent"),
        "",
        List.of(strings.getString("update.allow"), strings.getString("update.not_now")),
        1,
        1,
        PromptKind.QUESTION,
        PromptSpec.NONE);
  }
}
