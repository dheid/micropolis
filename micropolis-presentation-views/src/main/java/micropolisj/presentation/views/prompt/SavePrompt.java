package micropolisj.presentation.views.prompt;

import java.awt.Component;
import java.util.ResourceBundle;
import javax.swing.JOptionPane;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.SaveChoice;

/** Asks what to do with unsaved changes: Don't Save, Cancel or Save. */
@RequiredArgsConstructor
public final class SavePrompt {

  private final ResourceBundle strings;

  public SaveChoice ask(Component parent) {
    ButtonDialog dialog = dialog();
    dialog.show(parent, strings.getString("PRODUCT"));
    return choice(dialog);
  }

  ButtonDialog dialog() {
    return new ButtonDialog(
        strings.getString("main.save_query"),
        JOptionPane.WARNING_MESSAGE,
        strings,
        "main.dont_save",
        "main.cancel",
        "main.save");
  }

  /** Closing the dialog cancels, so that nothing gets lost by accident. */
  SaveChoice choice(ButtonDialog dialog) {
    if (dialog.isAnswer(strings.getString("main.save"))) {
      return SaveChoice.SAVE;
    }
    return dialog.isAnswer(strings.getString("main.dont_save"))
        ? SaveChoice.DISCARD
        : SaveChoice.CANCEL;
  }
}
