package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.TerrainShares;
import micropolisj.gameplay.setting.GameLevel;
import org.junit.jupiter.api.Test;

class GeneratedMapsTest {
  private static final int HARD_LEVEL = 2;

  @Test
  void suppliesMapOfNewCity() {
    GeneratedMaps maps = new GeneratedMaps(() -> new City(new Random(1)), city -> {});

    assertThat(maps.get().map()).isNotNull();
  }

  @Test
  void countsTheTerrainOfTheGeneratedMap() {
    City city = new City(new Random(1));
    GeneratedMaps maps = new GeneratedMaps(() -> city, played -> {});

    TerrainShares shares = maps.get().shares();

    assertThat(shares).isEqualTo(TerrainShares.ofTiles(city.getCityMap()));
  }

  @Test
  void playPassesCityToCallback() {
    List<City> played = new ArrayList<>();
    GeneratedMaps maps = new GeneratedMaps(() -> new City(new Random(1)), played::add);

    maps.get().play().accept(HARD_LEVEL);

    assertThat(played).hasSize(1);
  }

  @Test
  void playSetsChosenGameLevel() {
    List<City> played = new ArrayList<>();
    GeneratedMaps maps = new GeneratedMaps(() -> new City(new Random(1)), played::add);

    maps.get().play().accept(HARD_LEVEL);

    assertThat(played.get(0).getSettings().getOptions().gameLevel()).isEqualTo(HARD_LEVEL);
  }

  @Test
  void playSetsStartingFundsOfChosenLevel() {
    List<City> played = new ArrayList<>();
    GeneratedMaps maps = new GeneratedMaps(() -> new City(new Random(1)), played::add);

    maps.get().play().accept(HARD_LEVEL);

    assertThat(played.get(0).getBudget().getTotalFunds())
        .isEqualTo(GameLevel.getStartingFunds(HARD_LEVEL));
  }
}
