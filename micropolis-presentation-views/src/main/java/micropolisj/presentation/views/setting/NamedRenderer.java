package micropolisj.presentation.views.setting;

import java.awt.Component;
import java.util.function.Function;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/** Shows each value of a combo box by the text the model gives it. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class NamedRenderer<T> extends DefaultListCellRenderer {
  private static final long serialVersionUID = 1L;

  private final transient Function<T, String> names;

  @Override
  @SuppressWarnings("unchecked")
  public Component getListCellRendererComponent(
      JList<?> list, Object value, int index, boolean selected, boolean focused) {
    return super.getListCellRendererComponent(
        list, names.apply((T) value), index, selected, focused);
  }
}
