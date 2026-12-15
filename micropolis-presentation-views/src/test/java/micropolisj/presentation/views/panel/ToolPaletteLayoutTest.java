package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Container;
import java.awt.Point;
import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;
import micropolisj.subsystem.platform.Snapshot;
import org.junit.jupiter.api.Test;

/** The tools start at the top of the palette, right below the status bar. */
class ToolPaletteLayoutTest {

  @Test
  void putsTheToolsAtTheTop() {
    ToolPalette palette = new ToolPalette(tool -> {});
    palette.setSize(palette.getPreferredSize().width, 800);
    Snapshot.parts(palette, Container.class).forEach(Container::doLayout);
    AbstractButton first = Snapshot.parts(palette, AbstractButton.class).findFirst().orElseThrow();

    Point top = SwingUtilities.convertPoint(first.getParent(), first.getLocation(), palette);

    assertThat(top.y).isLessThanOrEqualTo(palette.getInsets().top);
  }
}
