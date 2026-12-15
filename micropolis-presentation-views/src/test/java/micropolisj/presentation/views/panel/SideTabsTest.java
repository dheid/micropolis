package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Container;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.Locale;
import java.util.Random;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import micropolisj.gameplay.City;
import micropolisj.subsystem.platform.Snapshot;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import micropolisj.testing.CityMaps;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The tabs of the side panel keep their places when one is chosen, also where the names of a
 * language need two rows.
 */
class SideTabsTest {

  @AfterEach
  void backToEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static SidePanel sidePanel() {
    City city = new City(new Random(1));
    MicropolisDrawingArea map = CityMaps.drawingArea(city);
    return new SidePanel(
        CityPanels.miniMapPanel(city, map, new JScrollPane(map)),
        new MessagesPane(),
        CityPanels.evaluationPane(city),
        CityPanels.graphsPane(city),
        CityPanels.notificationPane(city));
  }

  private static JTabbedPane laidOutTabs(SidePanel side) {
    side.setSize(side.getPreferredSize());
    Snapshot.parts(side, Container.class).forEach(Container::doLayout);
    return Snapshot.parts(side, JTabbedPane.class).findFirst().orElseThrow();
  }

  @Test
  void leaveTheFrameToTheTabs() {
    assertThat(Snapshot.parts(sidePanel(), JScrollPane.class))
        .allMatch(scroll -> scroll.getInsets().equals(new Insets(0, 0, 0, 0)));
  }

  @ParameterizedTest
  @ValueSource(strings = {"en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN"})
  void keepTheirPlacesWhenOneIsChosen(String language) {
    Locale.setDefault(Locale.forLanguageTag(language));
    SidePanel side = sidePanel();
    Rectangle messages = laidOutTabs(side).getBoundsAt(0);

    side.showGraphs();

    assertThat(laidOutTabs(side).getBoundsAt(0)).isEqualTo(messages);
  }
}
