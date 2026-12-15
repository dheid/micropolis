package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;
import javax.swing.JViewport;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Notices of messages the simulation sends without a place. */
class LocationlessNoticeTest {

  private final City city = new City(new Random(3));
  private final NotificationPane pane = CityPanels.notificationPane(city);

  @BeforeAll
  static void headless() {
    System.setProperty("java.awt.headless", "true");
    Locale.setDefault(Locale.ENGLISH);
  }

  private static Stream<Component> tree(Component component) {
    return component instanceof Container container
        ? Stream.concat(
            Stream.of(component),
            Stream.of(container.getComponents()).flatMap(LocationlessNoticeTest::tree))
        : Stream.of(component);
  }

  private Optional<Boolean> mapVisibility() {
    return tree(pane).filter(JViewport.class::isInstance).findFirst().map(this::isShownInPane);
  }

  /** Whether the component and every container between it and the pane are visible. */
  private boolean isShownInPane(Component component) {
    return Stream.iterate(component, part -> !pane.equals(part), Component::getParent)
        .allMatch(Component::isVisible);
  }

  @ParameterizedTest
  @EnumSource(
      names = {
        "HIGH_POLLUTION",
        "HIGH_CRIME",
        "HIGH_TRAFFIC",
        "POP_2K_REACHED",
        "POP_10K_REACHED",
        "POP_50K_REACHED",
        "POP_100K_REACHED",
        "POP_500K_REACHED"
      })
  void opensWithoutLocation(MicropolisMessage message) {
    pane.cityMessage(message, null);

    assertThat(pane.isVisible()).isTrue();
  }

  @Test
  void staysClosedForTickerOnlyMessage() {
    pane.cityMessage(MicropolisMessage.HIGH_TAXES, null);

    assertThat(pane.isVisible()).isFalse();
  }

  @Test
  void hidesMapWithoutLocation() {
    pane.cityMessage(MicropolisMessage.HIGH_CRIME, null);

    assertThat(mapVisibility()).contains(false);
  }

  @Test
  void showsMapAgainForLocatedMessage() {
    pane.cityMessage(MicropolisMessage.HIGH_CRIME, null);

    pane.cityMessage(MicropolisMessage.FIRE_REPORT, new CityLocation(10, 10));

    assertThat(mapVisibility()).contains(true);
  }

  @Test
  void leavesTheRoomOfTheMapToTheSidePanelWithoutLocation() {
    pane.showMessage(MicropolisMessage.HIGH_CRIME, 10, 10);
    int located = pane.getPreferredSize().height;

    pane.cityMessage(MicropolisMessage.HIGH_CRIME, null);

    assertThat(pane.getPreferredSize().height).isLessThan(located);
  }
}
