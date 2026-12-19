package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The budget of a loaded city, before the simulation takes its first step. */
class LoadedBudgetTest {

  private static BudgetNumbers reloaded(City city) throws IOException {
    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));
    return loaded.getBudgetNumbers().get();
  }

  private static BudgetNumbers afterTheFirstYear() throws IOException {
    City town = TownFixture.town(7);
    TownFixture.tick(town, 4000);
    return reloaded(town);
  }

  @Test
  void expectsTheTaxesOfTheResidents() throws IOException {
    assertThat(afterTheFirstYear().getTaxIncome()).isPositive();
  }

  @Test
  void expectsTheCostsOfTheRoadsAndRails() throws IOException {
    City city = TownFixture.flatCity(7);
    for (int x = 20; x < 30; x++) {
      TownFixture.buildOk(city, MicropolisTool.ROADS, x, 21);
      TownFixture.buildOk(city, MicropolisTool.RAIL, x, 25);
    }

    // on the easy level a tile of road costs 0.7 a year, one of rail twice as much
    assertThat(reloaded(city).getRoadRequest()).isEqualTo(21);
  }

  @Test
  void expectsTheCostsOfTheFireStations() throws IOException {
    City city = TownFixture.flatCity(7);
    TownFixture.buildOk(city, MicropolisTool.FIRE, 20, 20);

    assertThat(reloaded(city).getFireRequest()).isEqualTo(100);
  }

  @Test
  void expectsTheCostsOfThePoliceStations() throws IOException {
    City city = TownFixture.flatCity(7);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 20, 20);

    assertThat(reloaded(city).getPoliceRequest()).isEqualTo(100);
  }
}
