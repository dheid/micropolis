package micropolisj.presentation.views.setting;

import java.awt.Component;
import java.awt.Container;
import java.util.stream.Stream;
import javax.swing.AbstractButton;
import micropolisj.presentation.client.text.GuiStrings;

/** Finds the components of a panel and presses its buttons, as a player would. */
final class PanelClicks {

  private PanelClicks() {}

  static Stream<Component> components(Container root) {
    return Stream.of(root.getComponents())
        .flatMap(c ->
            c instanceof Container container
                ? Stream.concat(Stream.of(c), components(container))
                : Stream.of(c));
  }

  /** Presses the button whose label is the text of the key. */
  static void click(Container root, String key) {
    String label = GuiStrings.STRINGS.getString(key);
    components(root)
        .filter(c -> c instanceof AbstractButton b && label.equals(b.getText()))
        .map(AbstractButton.class::cast)
        .findFirst()
        .orElseThrow()
        .doClick();
  }
}
