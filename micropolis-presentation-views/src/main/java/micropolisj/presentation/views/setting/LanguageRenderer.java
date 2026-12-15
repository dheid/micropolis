package micropolisj.presentation.views.setting;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.Component;
import java.util.Locale;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

/** Shows each language by its own name. */
final class LanguageRenderer extends DefaultListCellRenderer {
  @Override
  public Component getListCellRendererComponent(
      JList<?> list, Object value, int index, boolean selected, boolean focused) {
    String code = (String) value;
    String name =
        code.isEmpty()
            ? STRINGS.getString("settings.language.system")
            : Locale.forLanguageTag(code).getDisplayName(Locale.forLanguageTag(code));
    return super.getListCellRendererComponent(list, name, index, selected, focused);
  }
}
