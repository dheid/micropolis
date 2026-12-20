package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class ScenarioDetailsTest {

  @Test
  void listsEveryScenarioInOrder() {
    assertThat(ScenarioDetails.all())
        .extracting(ScenarioDetails::scenario)
        .containsExactly(Scenario.values());
  }

  @Test
  void titlesTheScenario() {
    assertThat(ScenarioDetails.forScenario(Scenario.BERN).title())
        .isEqualTo(Scenario.BERN.getTitle());
  }

  @Test
  void statesTheYearOfTheScenario() {
    assertThat(ScenarioDetails.forScenario(Scenario.RIO_DE_JANEIRO).facts()).contains("2047");
  }

  @Test
  void statesWhatTheCityMustAchieve() {
    assertThat(ScenarioDetails.forScenario(Scenario.DETROIT).goal())
        .isEqualTo(GuiStrings.STRINGS.getString("scenarios.goal.CRIME_UNDER_CONTROL"));
  }

  @Test
  void writesTheBriefingAsParagraphsOfPlainText() {
    assertThat(ScenarioDetails.forScenario(Scenario.TOKYO).briefing())
        .doesNotContain("<")
        .contains("\n\n");
  }

  @Test
  void briefsThePlayerAboutBerlin() {
    assertThat(ScenarioDetails.forScenario(Scenario.BERLIN).briefing()).contains("Berlin");
  }

  @Test
  void showsTheCityOfBerlin() {
    assertThat(ShippedScenario.previewTiles(Scenario.BERLIN).getWidth()).isEqualTo(120);
  }

  @Test
  void showsTheCityOfTheScenarioAsItStarts() {
    assertThat(ShippedScenario.previewTiles(Scenario.BOSTON).getWidth()).isEqualTo(120);
  }
}
