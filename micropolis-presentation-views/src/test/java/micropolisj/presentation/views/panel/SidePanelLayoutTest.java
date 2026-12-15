package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Container;
import java.util.Random;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How the side panel shares its height when it is lower than its parts would like. */
class SidePanelLayoutTest {

  private final City city = new City(new Random(1));
  private final MicropolisDrawingArea map = CityMaps.drawingArea(city);
  private final MessagesPane messages = new MessagesPane();
  private final EvaluationPane evaluation = CityPanels.evaluationPane(city);
  private final SidePanel side =
      new SidePanel(
          CityPanels.miniMapPanel(city, map, new JScrollPane(map)),
          messages,
          evaluation,
          CityPanels.notificationPane(city));

  @BeforeEach
  void layOut() {
    // lower than the evaluation needs, as beside the map in a window of 1280 × 800
    side.setSize(side.getPreferredSize().width, 500);
    Snapshot.parts(side, Container.class).forEach(Container::doLayout);
  }

  @Test
  void showsTheMessagesAboveTheEvaluation() {
    assertThat(SwingUtilities.convertPoint(messages, 0, 0, side).y)
        .isLessThan(SwingUtilities.convertPoint(evaluation, 0, 0, side).y);
  }

  @Test
  void leavesRoomForTheMessagesBeforeTheFirstOne() {
    assertThat(SwingUtilities.getAncestorOfClass(JScrollPane.class, messages).getHeight())
        .isEqualTo(Spacing.length(120));
  }
}
