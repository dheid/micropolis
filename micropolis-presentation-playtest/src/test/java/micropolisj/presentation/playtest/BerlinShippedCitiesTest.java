package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The shipped cities of Berlin, the scenario of 1990 and the sample city of 2000, are the ones that
 * their scripts build (docs/BERLIN.md). Both come from one game, because the city of 2000 goes on
 * from that of 1990.
 */
class BerlinShippedCitiesTest {

  private static City shippedScenario;
  private static City builtScenario;
  private static City shippedSample;
  private static City builtSample;

  @BeforeAll
  static void buildTheCities(@TempDir Path folder) throws IOException {
    shippedScenario = ScriptedCityFiles.shipped("/scenarios/berlin.cty");
    shippedSample = ScriptedCityFiles.shipped("/cities/berlin.cty");
    BerlinCityFiles.build(folder);
    builtScenario = ScriptedCityFiles.built(folder, BerlinCityFiles.CITY_OF_1990);
    builtSample = ScriptedCityFiles.built(folder, BerlinCityFiles.CITY_OF_2000);
  }

  @Test
  void theScenarioMapIsTheOneTheScriptsBuild() {
    assertThat(ScriptedCityFiles.tiles(shippedScenario))
        .isEqualTo(ScriptedCityFiles.tiles(builtScenario));
  }

  @Test
  void theSampleMapIsTheOneTheScriptsBuild() {
    assertThat(ScriptedCityFiles.tiles(shippedSample))
        .isEqualTo(ScriptedCityFiles.tiles(builtSample));
  }

  @Test
  void theScenarioPlaysModernWithEveryRuleOff() {
    assertThat(shippedScenario.getSettings().getOptions())
        .extracting(CityOptions::mode, CityOptions::rules)
        .containsExactly(GameMode.MODERN, Set.of());
  }

  @Test
  void theSampleCityPlaysModernWithEveryRuleOff() {
    assertThat(shippedSample.getSettings().getOptions())
        .extracting(CityOptions::mode, CityOptions::rules)
        .containsExactly(GameMode.MODERN, Set.of());
  }

  @Test
  void theScenarioStartsWithAScoreBelow500() {
    assertThat(shippedScenario.getEvaluation().getCityScore()).isLessThan(500);
  }

  @Test
  void theScenarioHasItsFunds() {
    assertThat(shippedScenario.getBudget().getTotalFunds()).isEqualTo(20_000);
  }

  @Test
  void theSampleCityHasFundsToBuildOn() {
    assertThat(shippedSample.getBudget().getTotalFunds()).isEqualTo(20_000);
  }
}
