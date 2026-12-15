package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.views.dialog.NewCityPanelTest.find;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import javax.swing.JLabel;
import javax.swing.JList;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.scenario.ShippedScenario;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.subsystem.render.OverlayMapView;
import micropolisj.testing.CityPanels;
import org.junit.jupiter.api.Test;

class ScenarioPanelDetailsTest {
  private final ScenarioPanel panel =
      CityPanels.scenarioPanel(() -> new City(new Random(1)), scenario -> {}, () -> {});

  private JList<?> list() {
    return find(panel, JList.class).get(0);
  }

  @Test
  void briefsAboutTheSelectedScenario() {
    list().setSelectedValue(Scenario.TOKYO, false);

    assertThat(find(panel, JLabel.class))
        .extracting(JLabel::getText)
        .anyMatch(text -> text.contains(ShippedScenario.briefing(Scenario.TOKYO)));
  }

  @Test
  void showsTheGoalOfTheSelectedScenario() {
    list().setSelectedValue(Scenario.DETROIT, false);

    assertThat(find(panel, JLabel.class))
        .extracting(JLabel::getText)
        .anyMatch(text ->
            text.contains(GuiStrings.STRINGS.getString("scenarios.goal.CRIME_UNDER_CONTROL")));
  }

  @Test
  void showsTheYearOfTheSelectedScenario() {
    list().setSelectedValue(Scenario.RIO_DE_JANEIRO, false);

    assertThat(find(panel, JLabel.class))
        .extracting(JLabel::getText)
        .anyMatch(text -> text.contains("2047"));
  }

  @Test
  void showsTheCityOfTheSelectedScenario() {
    OverlayMapView before = find(panel, OverlayMapView.class).get(0);

    list().setSelectedValue(Scenario.BOSTON, false);

    assertThat(find(panel, OverlayMapView.class)).singleElement().isNotSameAs(before);
  }
}
