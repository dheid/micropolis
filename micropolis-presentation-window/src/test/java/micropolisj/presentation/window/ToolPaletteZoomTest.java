package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.AbstractButton;
import javax.swing.Box;
import javax.swing.JPanel;
import micropolisj.presentation.views.panel.ToolPalette;
import micropolisj.subsystem.platform.InterfaceLook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The tool icons follow the interface size and still fit on a small screen. */
class ToolPaletteZoomTest {

  @BeforeEach
  void zoom() {
    InterfaceLook.zoom(2);
  }

  @AfterEach
  void restore() {
    InterfaceLook.zoom(1);
  }

  private static AbstractButton firstTool(ToolPalette palette) {
    JPanel grid = (JPanel) palette.getComponent(0);
    Box row = (Box) grid.getComponent(2);
    return (AbstractButton) row.getComponent(0);
  }

  @Test
  void enlargesTheToolIcons() {
    assertThat(firstTool(new ToolPalette(tool -> {})).getIcon().getIconWidth()).isEqualTo(68);
  }

  @Test
  void keepsAllToolsOnASmallScreen() {
    // the most that the look and feel adds on Windows and Linux (175 %)
    InterfaceLook.zoom(1.75f);

    // 1280 x 800 less the title and menu bar
    assertThat(new ToolPalette(tool -> {}).getPreferredSize().height).isLessThanOrEqualTo(740);
  }
}
