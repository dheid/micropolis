package micropolisj.presentation.views.setting;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/** Shows each value of an enum by its translated name, found under the given key prefix. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ChoiceRenderer extends DefaultListCellRenderer {
  private static final long serialVersionUID = 1L;

  private final String keyPrefix;

  @Override
  public Component getListCellRendererComponent(
      JList<?> list, Object value, int index, boolean selected, boolean focused) {
    String name = STRINGS.getString(keyPrefix + ((Enum<?>) value).name());
    return super.getListCellRendererComponent(list, name, index, selected, focused);
  }
}
