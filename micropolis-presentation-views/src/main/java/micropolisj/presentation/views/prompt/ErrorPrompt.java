package micropolisj.presentation.views.prompt;

import java.awt.Component;
import java.awt.Window;
import java.util.ResourceBundle;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.ErrorChoice;
import micropolisj.subsystem.platform.Spacing;

/**
 * Tells the player that something went wrong. The details of an unexpected error unfold inside the
 * same dialog.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorPrompt {

  private static final int MESSAGE_COLUMNS = 40;

  private final ResourceBundle strings;
  private final String title;
  private final String message;
  private final String details;

  public static ErrorPrompt plain(ResourceBundle strings, String message) {
    return new ErrorPrompt(strings, strings.getString("main.error_caption"), message, "");
  }

  public static ErrorPrompt unexpected(ResourceBundle strings, String message, String details) {
    return new ErrorPrompt(strings, strings.getString("main.error_unexpected"), message, details);
  }

  public ErrorChoice ask(Component parent) {
    ButtonDialog dialog = dialog();
    dialog.show(parent, title);
    return choice(dialog);
  }

  ButtonDialog dialog() {
    JTextArea text = text(message);
    text.setLineWrap(true);
    text.setWrapStyleWord(true);
    text.setColumns(MESSAGE_COLUMNS);
    text.setOpaque(false);
    text.setFocusable(false);
    if (details.isEmpty()) {
      return new ButtonDialog(
          new Object[] {text}, JOptionPane.ERROR_MESSAGE, strings, "main.error_close");
    }
    JScrollPane trace = new JScrollPane(text(details));
    trace.setPreferredSize(Spacing.size(480, 240));
    trace.setVisible(false);
    JToggleButton toggle = new JToggleButton(strings.getString("main.error_show_stacktrace"));
    toggle.addActionListener(evt -> {
      trace.setVisible(toggle.isSelected());
      Window window = SwingUtilities.getWindowAncestor(toggle);
      if (window != null) {
        window.pack();
      }
    });
    return new ButtonDialog(
        new Object[] {text, toggle, trace},
        JOptionPane.ERROR_MESSAGE,
        strings,
        "main.error_shutdown",
        "main.error_close");
  }

  ErrorChoice choice(ButtonDialog dialog) {
    return dialog.isAnswer(strings.getString("main.error_shutdown"))
        ? ErrorChoice.SHUT_DOWN
        : ErrorChoice.CLOSE;
  }

  private static JTextArea text(String content) {
    JTextArea area = new JTextArea(content);
    area.setEditable(false);
    return area;
  }
}
