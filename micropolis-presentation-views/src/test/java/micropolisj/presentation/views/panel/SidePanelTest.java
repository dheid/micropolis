package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import java.util.stream.IntStream;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The panel right of the map: mini map, messages and evaluation. */
class SidePanelTest {

  private final City city = new City(new Random(1));
  private final MicropolisDrawingArea map = CityMaps.drawingArea(city);
  private final MiniMapPanel miniMap = CityPanels.miniMapPanel(city, map, new JScrollPane(map));
  private final SidePanel side =
      new SidePanel(
          miniMap,
          new MessagesPane(),
          CityPanels.evaluationPane(city),
          CityPanels.notificationPane(city));

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private JTabbedPane tabs() {
    return Snapshot.parts(side, JTabbedPane.class).findFirst().orElseThrow();
  }

  private String shownTab() {
    return tabs().getTitleAt(tabs().getSelectedIndex());
  }

  @Test
  void startsWithTheMessages() {
    assertThat(shownTab()).isEqualTo(GuiStrings.STRINGS.getString("side.messages"));
  }

  @Test
  void showsTheEvaluationOnRequest() {
    side.showEvaluation();

    assertThat(shownTab()).isEqualTo(GuiStrings.STRINGS.getString("side.evaluation"));
  }

  @Test
  void leavesTheGraphsToTheirOwnPanelBelowTheMap() {
    assertThat(IntStream.range(0, tabs().getTabCount()).mapToObj(tabs()::getTitleAt))
        .containsExactly(
            GuiStrings.STRINGS.getString("side.messages"),
            GuiStrings.STRINGS.getString("side.evaluation"));
  }

  @Test
  void explainsEveryTab() {
    assertThat(IntStream.range(0, tabs().getTabCount()).mapToObj(tabs()::getToolTipTextAt))
        .allMatch(tip -> tip != null && !tip.isBlank());
  }

  @Test
  void shrinksTheMiniMapToANarrowWidth() {
    assertThat(miniMap.getView().getPreferredSize().width).isEqualTo(Spacing.length(260));
  }

  @Test
  void isAsWideAsTheMiniMap() {
    assertThat(side.getPreferredSize().width).isEqualTo(miniMap.getPreferredSize().width);
  }
}
