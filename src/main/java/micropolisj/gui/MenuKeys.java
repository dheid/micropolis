package micropolisj.gui;

import javax.swing.JMenuItem;
import javax.swing.KeyStroke;

/** Applies the mnemonics and shortcuts that the resource bundle defines for menus. */
final class MenuKeys {

  private MenuKeys() {}

  static void apply(JMenuItem item, String key) {
    if (MainWindow.strings.containsKey(key + ".key")) {
      String mnemonic = MainWindow.strings.getString(key + ".key");
      item.setMnemonic(KeyStroke.getKeyStroke(mnemonic).getKeyCode());
    }
    if (MainWindow.strings.containsKey(key + ".shortcut")) {
      String shortcut = MainWindow.strings.getString(key + ".shortcut");
      item.setAccelerator(KeyStroke.getKeyStroke(shortcut));
    }
  }
}
