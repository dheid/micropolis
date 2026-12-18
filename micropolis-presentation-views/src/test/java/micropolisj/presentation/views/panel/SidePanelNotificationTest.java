package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.Locale;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The notification about a place, which the side panel shows in place of the messages. */
class SidePanelNotificationTest {
  /** Wider than the side panel starts, as after the player widened it. */
  private static final int WIDE = 600;

  private final City city = new City(new Random(1));
  private final MicropolisDrawingArea map = CityMaps.drawingArea(city);
  private final MessagesPane messages = new MessagesPane();
  private final JComponent evaluation = CityPanels.evaluationStandIn();
  private final JPanel notification = new JPanel();
  private final NotificationBoard board = CityPanels.notificationBoard(city);
  private final SidePanel side =
      new SidePanel(
          CityPanels.miniMapPanel(city, map, new JScrollPane(map)),
          messages,
          evaluation,
          notification,
          board);

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @BeforeEach
  void layOut() {
    // lower than all its parts would like, as beside the map in a window of 1280 × 800
    side.setSize(WIDE, 500);
    layOutAll();
  }

  private void layOutAll() {
    Snapshot.parts(side, Container.class).forEach(Container::doLayout);
  }

  private void notifyOfAMonster() {
    board.cityMessage(MicropolisMessage.MONSTER_REPORT, new CityLocation(30, 24));
    layOutAll();
    // the second pass lays out the parts that the first one gave a new size
    layOutAll();
  }

  private static Component scrollOf(Component content) {
    return SwingUtilities.getAncestorOfClass(JScrollPane.class, content);
  }

  @Test
  void hidesTheMessagesWhileItShowsANotification() {
    notifyOfAMonster();

    assertThat(scrollOf(messages).isVisible()).isFalse();
  }

  @Test
  void showsTheMessagesAgainWhenTheNotificationCloses() {
    notifyOfAMonster();

    board.dismiss();

    assertThat(scrollOf(messages).isVisible()).isTrue();
  }

  @Test
  void givesTheNotificationTheHeightItNeedsWhenThePanelIsHighEnough() {
    side.setSize(WIDE, 1000);
    layOutAll();
    notifyOfAMonster();

    assertThat(notification.getHeight())
        .isGreaterThanOrEqualTo(notification.getPreferredSize().height);
  }

  @Test
  void keepsTheEvaluationAsHighAsBeforeTheNotification() {
    int before = scrollOf(evaluation).getHeight();

    notifyOfAMonster();

    assertThat(scrollOf(evaluation).getHeight()).isGreaterThanOrEqualTo(before);
  }
}
