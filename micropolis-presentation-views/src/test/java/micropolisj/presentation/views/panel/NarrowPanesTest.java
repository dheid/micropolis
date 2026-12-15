package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Container;
import java.util.Locale;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JLabel;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.platform.Spacing;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The graphs and the notification fit into the narrow side panel. */
class NarrowPanesTest {
  private static final int SIDE_PANEL_WIDTH = 260;

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static NotificationPane notifiedOfCrime() {
    NotificationPane pane = CityPanels.notificationPane(new City(new Random(1)));
    pane.showMessage(MicropolisMessage.HIGH_CRIME, 30, 24);
    return pane;
  }

  @Test
  void graphsPaneFitsIntoTheNarrowSidePanel() {
    assertThat(CityPanels.graphsPane(new City(new Random(1))).getPreferredSize().width)
        .isLessThanOrEqualTo(Spacing.length(240));
  }

  @Test
  void graphsPaneHasNoButtonToCloseIt() {
    assertThat(Snapshot.parts(CityPanels.graphsPane(new City(new Random(1))), JButton.class))
        .isEmpty();
  }

  @Test
  void notificationPaneFitsIntoTheNarrowSidePanel() {
    assertThat(notifiedOfCrime().getPreferredSize().width)
        .isLessThanOrEqualTo(Spacing.length(SIDE_PANEL_WIDTH));
  }

  @Test
  void notificationPaneGivesTheTextItsOwnLines() {
    NotificationPane pane = notifiedOfCrime();

    pane.setSize(Spacing.length(SIDE_PANEL_WIDTH), pane.getPreferredSize().height);
    Snapshot.parts(pane, Container.class).forEach(Container::doLayout);

    // the text below the picture, as wide as the pane
    assertThat(
            Snapshot.parts(pane, JLabel.class)
                .filter(label -> label.getText() != null && label.getText().startsWith("<html>"))
                .findFirst()
                .orElseThrow()
                .getWidth())
        .isGreaterThan(Spacing.length(200));
  }
}
