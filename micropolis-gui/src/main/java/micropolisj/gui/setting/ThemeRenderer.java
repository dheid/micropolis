package micropolisj.gui.setting;

import static micropolisj.gui.text.GuiStrings.STRINGS;

import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import micropolisj.gui.platform.InterfaceTheme;

/** Shows each theme by its translated name. */
final class ThemeRenderer extends DefaultListCellRenderer {
  private static final long serialVersionUID = 1L;

  @Override
  public Component getListCellRendererComponent(
      JList<?> list, Object value, int index, boolean selected, boolean focused) {
    String name = STRINGS.getString("settings.theme." + ((InterfaceTheme) value).name());
    return super.getListCellRendererComponent(list, name, index, selected, focused);
  }
}
