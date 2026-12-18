package micropolisj.presentation.window;

import static micropolisj.presentation.compose.PromptDialogKt.askPrompt;

import java.util.ResourceBundle;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.presentation.compose.dialog.DialogHost;
import micropolisj.presentation.compose.dialog.DialogSize;

/**
 * Shows a {@link PromptSpec} as composables in a dialog of the game; an untested adapter like the
 * other dialog hosts (AGENTS.md 5.4a).
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ComposePromptDialog implements PromptDialog {

  private static final int WIDTH = 480;
  private static final int HEIGHT = 170;
  private static final int HEIGHT_WITH_DETAILS = 440;

  private final DialogHost host;
  private final ResourceBundle strings;
  private final Supplier<InterfaceTheme> theme;
  private final float zoom;

  @Override
  public CompletionStage<Integer> ask(PromptSpec spec) {
    return askPrompt(
        host,
        spec.title(),
        spec.message(),
        spec.details(),
        strings.getString("main.error_show_stacktrace"),
        spec.buttons(),
        spec.defaultButton(),
        spec.cancelButton(),
        theme.get(),
        zoom,
        new DialogSize(WIDTH, spec.hasDetails() ? HEIGHT_WITH_DETAILS : HEIGHT));
  }
}
