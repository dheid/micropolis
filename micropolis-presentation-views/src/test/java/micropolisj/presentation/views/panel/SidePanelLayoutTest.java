package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Container;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;
import micropolisj.gameplay.City;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How the side panel shares its height when it is lower than its parts would like. */
class SidePanelLayoutTest {

  private final City city = new City(new Random(1));
  private final JComponent messages = new JPanel();
  private final JComponent evaluation = CityPanels.evaluationStandIn();
  private final SidePanel side =
      new SidePanel(
          CityPanels.miniMapStandIn(),
          messages,
          evaluation,
          new JPanel(),
          CityPanels.notificationBoard(city));

  @BeforeEach
  void layOut() {
    // lower than the evaluation needs, as beside the map in a window of 1280 × 800
    side.setSize(side.getPreferredSize().width, 500);
    Snapshot.parts(side, Container.class).forEach(Container::doLayout);
  }

  @Test
  void drawsALineAboveTheEvaluation() {
    JLabel heading =
        Snapshot.parts(side, JLabel.class)
            .filter(label -> STRINGS.getString("side.evaluation").equals(label.getText()))
            .findFirst()
            .orElseThrow();

    assertThat(Snapshot.parts(heading.getParent(), JSeparator.class)).isNotEmpty();
  }

  @Test
  void showsTheMessagesAboveTheEvaluation() {
    assertThat(SwingUtilities.convertPoint(messages, 0, 0, side).y)
        .isLessThan(SwingUtilities.convertPoint(evaluation, 0, 0, side).y);
  }

  @Test
  void leavesRoomForTheMessagesBeforeTheFirstOne() {
    assertThat(messages.getHeight()).isEqualTo(Spacing.length(120));
  }
}
