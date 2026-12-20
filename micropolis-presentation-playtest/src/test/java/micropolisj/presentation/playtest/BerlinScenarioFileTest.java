package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The shipped city of the Berlin scenario is the one that its scripts build (docs/BERLIN.md). */
class BerlinScenarioFileTest {

  private static City shipped;
  private static City built;

  @BeforeAll
  static void buildTheCity(@TempDir Path folder) throws IOException {
    shipped = BerlinCityFiles.shipped("/scenarios/berlin.cty");
    built =
        BerlinCityFiles.build(
            folder.resolve("berlin.cty"),
            "1990-network.jsonl",
            "1990-west.jsonl",
            "1990-east.jsonl",
            "1990-grow.jsonl");
  }

  @Test
  void theShippedMapIsTheOneTheScriptsBuild() {
    assertThat(BerlinCityFiles.tiles(shipped)).isEqualTo(BerlinCityFiles.tiles(built));
  }

  @Test
  void theCityStartsWithAScoreBelow500() {
    assertThat(shipped.getEvaluation().getCityScore()).isLessThan(500);
  }

  @Test
  void theCityHasTheFundsOfTheScenario() {
    assertThat(shipped.getBudget().getTotalFunds()).isEqualTo(20_000);
  }
}
