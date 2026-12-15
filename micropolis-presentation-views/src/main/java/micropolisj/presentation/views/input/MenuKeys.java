package micropolisj.presentation.views.input;

import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import micropolisj.presentation.client.text.GuiStrings;

/** Applies the mnemonics and shortcuts that the resource bundle defines for menus. */
public final class MenuKeys {

  private MenuKeys() {}

  public static void apply(JMenuItem item, String key) {
    if (GuiStrings.STRINGS.containsKey(key + ".key")) {
      String mnemonic = GuiStrings.STRINGS.getString(key + ".key");
      item.setMnemonic(KeyStroke.getKeyStroke(mnemonic).getKeyCode());
    }
    if (GuiStrings.STRINGS.containsKey(key + ".shortcut")) {
      String shortcut = GuiStrings.STRINGS.getString(key + ".shortcut");
      item.setAccelerator(KeyStroke.getKeyStroke(shortcut));
    }
  }
}
