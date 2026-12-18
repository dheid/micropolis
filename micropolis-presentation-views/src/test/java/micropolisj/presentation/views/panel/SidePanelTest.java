package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.awt.Insets;
import java.util.Locale;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The panel right of the map: mini map, messages and evaluation, one below the other. */
class SidePanelTest {

  private final City city = new City(new Random(1));
  private final MicropolisDrawingArea map = CityMaps.drawingArea(city);
  private final MiniMapPanel miniMap = CityPanels.miniMapPanel(city, map, new JScrollPane(map));
  private final MessagesPane messages = new MessagesPane();
  private final JComponent evaluation = CityPanels.evaluationStandIn();
  private final SidePanel side =
      new SidePanel(
          miniMap, messages, evaluation, new JPanel(), CityPanels.notificationBoard(city));

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private FoldingPane foldOf(Component part) {
    return Snapshot.parts(side, FoldingPane.class)
        .filter(fold -> SwingUtilities.isDescendingFrom(part, fold.getTopComponent()))
        .findFirst()
        .orElseThrow();
  }

  private void layOut() {
    side.setSize(side.getPreferredSize().width, 900);
    Snapshot.parts(side, Container.class).forEach(Container::doLayout);
  }

  @Test
  void showsNoTabs() {
    assertThat(Snapshot.parts(side, JTabbedPane.class)).isEmpty();
  }

  @Test
  void titlesTheMessagesAndTheEvaluation() {
    assertThat(Snapshot.parts(side, JLabel.class).map(JLabel::getText))
        .contains(
            GuiStrings.STRINGS.getString("side.messages"),
            GuiStrings.STRINGS.getString("side.evaluation"));
  }

  @Test
  void foldsTheMiniMap() {
    FoldingPane fold = foldOf(miniMap);

    fold.fold();

    assertThat(fold.isFolded()).isTrue();
  }

  @Test
  void unfoldsTheEvaluationOnRequest() {
    layOut();
    FoldingPane fold = foldOf(messages);
    fold.fold();

    side.showEvaluation();

    assertThat(fold.isFolded()).isFalse();
  }

  @Test
  void leavesTheFrameToThePanel() {
    assertThat(Snapshot.parts(side, JScrollPane.class))
        .allMatch(scroll -> scroll.getInsets().equals(new Insets(0, 0, 0, 0)));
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
