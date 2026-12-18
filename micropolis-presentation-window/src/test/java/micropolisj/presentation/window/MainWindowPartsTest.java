package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.views.panel.ToolPalette;
import org.junit.jupiter.api.Test;

class MainWindowPartsTest {
  private static <T> List<T> find(Container root, Class<T> type) {
    List<T> found = new ArrayList<>();
    for (Component c : root.getComponents()) {
      if (type.isInstance(c)) {
        found.add(type.cast(c));
      }
      if (c instanceof Container container) {
        found.addAll(find(container, type));
      }
    }
    return found;
  }

  private static List<String> labels(Container root) {
    return find(root, JLabel.class).stream().map(JLabel::getText).toList();
  }

  @Test
  void theToolPaletteReportsTheChosenTool() {
    List<MicropolisTool> chosen = new ArrayList<>();
    ToolPalette palette = new ToolPalette(chosen::add);
    find(palette, AbstractButton.class).getFirst().doClick();

    assertThat(chosen).containsExactly(MicropolisTool.BULLDOZER);
  }

  @Test
  void theToolPaletteShowsThePriceOfTheChosenTool() {
    ToolPalette palette = new ToolPalette(tool -> {});
    find(palette, AbstractButton.class).getFirst().doClick();

    assertThat(labels(palette)).contains(GameFormats.funds(MicropolisTool.BULLDOZER.getCost()));
  }
}
