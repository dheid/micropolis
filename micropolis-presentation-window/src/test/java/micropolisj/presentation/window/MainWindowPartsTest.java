package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.views.panel.MiniMapPanel;
import micropolisj.presentation.views.panel.StatusPanel;
import micropolisj.presentation.views.panel.ToolPalette;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

class MainWindowPartsTest {
  private final City city = new City(new Random(1));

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
  void theStatusShowsTheFunds() {
    city.getBudget().setTotalFunds(1234);
    StatusPanel status = new StatusPanel();
    status.showFunds(city.getBudget());

    assertThat(find(status, AbstractButton.class))
        .extracting(AbstractButton::getText)
        .containsExactly(GameFormats.funds(1234));
  }

  @Test
  void theStatusShowsTheDate() {
    StatusPanel status = new StatusPanel();
    status.showCensus(city.getSimulation().time(), city.getPopulation().getAsInt());

    assertThat(labels(status))
        .contains(GameFormats.date(city.getSimulation().time().getCityTime()));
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

  @Test
  void theMiniMapNamesTheChosenOverlay() {
    MicropolisDrawingArea map = CityMaps.drawingArea(city);
    MiniMapPanel miniMap = CityPanels.miniMapPanel(city, map, new JScrollPane(map));
    JMenuItem pollution = find(miniMap, JMenuBar.class).getFirst().getMenu(1).getItem(4);
    pollution.doClick();

    assertThat(find(miniMap, JLabel.class))
        .anyMatch(label -> pollution.getText().equals(label.getText()));
  }

  @Test
  void theMiniMapShowsTheLegendOfTheChosenOverlay() {
    MicropolisDrawingArea map = CityMaps.drawingArea(city);
    MiniMapPanel miniMap = CityPanels.miniMapPanel(city, map, new JScrollPane(map));
    JMenuBar menus = find(miniMap, JMenuBar.class).getFirst();
    menus.getMenu(1).getItem(0).doClick();

    assertThat(find(miniMap, JLabel.class)).anyMatch(label -> label.getIcon() != null);
  }
}
