package micropolisj.presentation.views.setting;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.Component;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import micropolisj.foundation.setting.UiScale;

final class UiScaleRenderer extends DefaultListCellRenderer {
  private static final long serialVersionUID = 1L;

  @Override
  public Component getListCellRendererComponent(
      JList<?> list, Object value, int index, boolean selected, boolean focused) {
    int percent = (Integer) value;
    String name =
        percent == UiScale.AUTOMATIC
            ? STRINGS.getString("settings.ui_scale.automatic")
            : NumberFormat.getPercentInstance(Locale.getDefault(Locale.Category.FORMAT))
                .format(percent / 100.0);
    return super.getListCellRendererComponent(list, name, index, selected, focused);
  }
}
