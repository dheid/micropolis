package micropolisj.presentation.window;

import static micropolisj.presentation.compose.PromptDialogKt.askPrompt;
import static micropolisj.subsystem.platform.InterfaceLook.zoomFactor;

import java.awt.Component;
import java.util.ResourceBundle;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.subsystem.platform.Spacing;

/**
 * Shows a {@link PromptSpec} as composables in a modal dialog until the window itself is Compose;
 * an untested adapter like the other dialog hosts (AGENTS.md 5.4a).
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ComposePromptDialog implements PromptDialog {

  private static final int WIDTH = 480;
  private static final int HEIGHT = 170;
  private static final int HEIGHT_WITH_DETAILS = 440;

  private final Component parent;
  private final ResourceBundle strings;
  private final Supplier<InterfaceTheme> theme;

  /** Waits until the player has answered or closed the dialog. */
  @Override
  public int ask(PromptSpec spec) {
    return askPrompt(
        parent,
        spec.title(),
        spec.message(),
        spec.details(),
        strings.getString("main.error_show_stacktrace"),
        spec.buttons(),
        spec.defaultButton(),
        spec.cancelButton(),
        theme.get(),
        zoomFactor(),
        Spacing.size(WIDTH, spec.hasDetails() ? HEIGHT_WITH_DETAILS : HEIGHT));
  }
}
