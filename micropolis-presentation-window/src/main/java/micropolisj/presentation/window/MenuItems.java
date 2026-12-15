package micropolisj.presentation.window;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.views.input.MenuKeys;

/** Creates localized menu entries whose actions report their failures. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MenuItems {
  private final ErrorReporter errors;

  static JMenu menu(String key) {
    JMenu menu = new JMenu(GuiStrings.STRINGS.getString(key));
    MenuKeys.apply(menu, key);
    return menu;
  }

  JMenuItem add(JMenu menu, String key, Runnable action) {
    return addItem(menu, new JMenuItem(), key, action);
  }

  JMenuItem addItem(JMenu menu, JMenuItem item, String key, Runnable action) {
    item.setText(GuiStrings.STRINGS.getString(key));
    MenuKeys.apply(item, key);
    onClick(item, action);
    menu.add(item);
    return item;
  }

  void onClick(JMenuItem item, Runnable action) {
    item.addActionListener(evt -> errors.guard(action));
  }
}
