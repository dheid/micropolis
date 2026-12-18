package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Container;
import java.util.Arrays;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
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
  private final JComponent evaluation = CityPanels.evaluationStandIn();
  private final SidePanel side =
      new SidePanel(
          CityPanels.miniMapPanel(city, map, new JScrollPane(map)),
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
  void keepsItsWidthWhenTheCaptionOfTheMiniMapIsWider() {
    int width = side.getPreferredSize().width;
    String overlay = STRINGS.getString("menu.overlays.POPDEN_OVERLAY");
    Snapshot.parts(side, JMenu.class)
        .flatMap(menu -> Arrays.stream(menu.getMenuComponents()))
        .map(JMenuItem.class::cast)
        .filter(item -> item.getText().equals(overlay))
        .findFirst()
        .orElseThrow()
        .doClick();

    // larger text, as with a larger interface, where the caption outgrows the map; a window passes
    // the change up to the layouts that measured the caption before, here that is done by hand
    JLabel caption =
        Snapshot.parts(side, JLabel.class)
            .filter(label -> overlay.equals(label.getText()))
            .findFirst()
            .orElseThrow();
    caption.setFont(caption.getFont().deriveFont(40f));
    for (Container measured = caption; measured != null; measured = measured.getParent()) {
      measured.invalidate();
    }

    assertThat(side.getPreferredSize().width).isEqualTo(width);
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
    assertThat(SwingUtilities.getAncestorOfClass(JScrollPane.class, messages).getHeight())
        .isEqualTo(Spacing.length(120));
  }
}
