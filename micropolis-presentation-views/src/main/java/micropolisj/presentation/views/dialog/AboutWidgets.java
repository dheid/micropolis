package micropolisj.presentation.views.dialog;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.util.ResourceBundle;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Spacing;

/** The building blocks of the {@link AboutPanel}. */
final class AboutWidgets {

  private static final ResourceBundle STRINGS = GuiStrings.STRINGS;
  private static final int GAP = 8;
  private static final int TEXT_COLUMNS = 40;
  private static final int TAB_HEIGHT = 220;

  /** Keeps the dialog on 1280 x 800 at the largest zoom, where the tabs scroll instead. */
  private static final int MAX_TAB_PIXELS = 270;

  private AboutWidgets() {}

  static void addTab(JTabbedPane tabs, String key, JComponent content) {
    JScrollPane scroll = new JScrollPane(content);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.getVerticalScrollBar().setUnitIncrement(Spacing.length(2 * GAP));
    int height = Math.min(Spacing.length(TAB_HEIGHT), MAX_TAB_PIXELS);
    scroll.setPreferredSize(new Dimension(textWidth(), height));
    tabs.addTab(STRINGS.getString(key), scroll);
    tabs.setMnemonicAt(tabs.getTabCount() - 1, mnemonic(key));
  }

  static JTextArea text(String content) {
    JTextArea text = new JTextArea(content);
    text.setEditable(false);
    text.setOpaque(false);
    text.setLineWrap(true);
    text.setWrapStyleWord(true);
    text.setFont(new JLabel().getFont());
    text.setBorder(Spacing.border(GAP / 2, GAP / 2, GAP / 2, GAP / 2));
    text.setCaretPosition(0);
    // gives the wrapped height before the first layout
    text.setSize(textWidth(), Short.MAX_VALUE);
    return text;
  }

  private static int textWidth() {
    return new JTextArea(1, TEXT_COLUMNS).getPreferredSize().width;
  }

  static JPanel column() {
    JPanel column = new JPanel();
    column.setLayout(new BoxLayout(column, BoxLayout.PAGE_AXIS));
    return column;
  }

  static JComponent row(JComponent... parts) {
    JPanel row =
        new JPanel(
            new FlowLayout(FlowLayout.LEADING, Spacing.length(GAP / 2), Spacing.length(GAP / 2)));
    for (JComponent part : parts) {
      row.add(part);
    }
    return row;
  }

  static void stack(JPanel column, JComponent... parts) {
    for (JComponent part : parts) {
      part.setAlignmentX(Component.LEFT_ALIGNMENT);
      column.add(part);
    }
  }

  static JButton button(String key) {
    JButton button = new JButton(STRINGS.getString(key));
    button.setMnemonic(mnemonic(key));
    return button;
  }

  private static int mnemonic(String key) {
    return KeyEvent.getExtendedKeyCodeForChar(STRINGS.getString(key + ".key").charAt(0));
  }
}
