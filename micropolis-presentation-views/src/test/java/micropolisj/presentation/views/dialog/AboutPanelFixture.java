package micropolisj.presentation.views.dialog;

import java.awt.Component;
import java.awt.Container;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.text.JTextComponent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.build.BuildInfo;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.RuntimeInfo;

/** An About panel with a browser and a clipboard that only remember what they were given. */
@Getter(AccessLevel.PACKAGE)
final class AboutPanelFixture {

  private final List<URI> opened = new ArrayList<>();
  private final List<String> copied = new ArrayList<>();
  @Setter private boolean browserWorks = true;
  private boolean closed;
  private final JLabel title = new JLabel("Title from outside");

  private final AboutPanel panel =
      new AboutPanel(
          new BuildInfo("2.2.0", "69b9309"),
          new RuntimeInfo("25.0.1", "Vendor", "Linux 6.1 (amd64)"),
          title,
          address -> {
            opened.add(address);
            return browserWorks;
          },
          copied::add,
          () -> {
            closed = true;
          });

  Stream<Component> components() {
    return componentsOf(panel);
  }

  Stream<AbstractButton> buttons() {
    return components().filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast);
  }

  void click(String key) {
    String label = GuiStrings.STRINGS.getString(key);
    buttons().filter(b -> b.getText().startsWith(label)).findFirst().orElseThrow().doClick();
  }

  String texts() {
    return components()
        .filter(JTextComponent.class::isInstance)
        .map(c -> ((JTextComponent) c).getText())
        .reduce("", (a, b) -> a + "\n" + b);
  }

  private static Stream<Component> componentsOf(Container root) {
    return Stream.of(root.getComponents())
        .flatMap(c ->
            c instanceof Container container
                ? Stream.concat(Stream.of(c), componentsOf(container))
                : Stream.of(c));
  }
}
