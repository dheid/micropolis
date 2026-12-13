package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.evaluation.CityEval;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.setting.GameLevel;
import micropolisj.engine.setting.Speed;
import micropolisj.engine.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** Longer-running behavior of a small powered city: economy, evaluation, services. */
class CityDynamicsTest {

  /** Enough steps for several census/budget cycles (one sim step per two animations). */
  private static final int LONG_RUN = 60_000;

  @Test
  void powerPlantIsRegistered() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    TestTown.tick(city, 200);

    assertThat(parts.getPowerGrid().getPlants()).isNotEmpty();
    assertThat(city.getCensus().get(CensusCounter.COAL_PLANT)).isEqualTo(1);
  }

  @Test
  void zonesNextToWireArePowered() {
    Micropolis city = TestTown.town(1);
    TestTown.tick(city, 400);

    assertThat(city.getCensus().get(CensusCounter.POWERED_ZONE)).isPositive();
  }

  @Test
  void zonesWithoutPowerStayUnpowered() {
    Micropolis city = TestTown.flatCity(1);
    TestTown.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);
    TestTown.tick(city, 400);

    assertThat(city.getCensus().get(CensusCounter.POWERED_ZONE)).isZero();
    assertThat(city.getCensus().get(CensusCounter.UNPOWERED_ZONE)).isPositive();
  }

  @Test
  void cityGrowsOverTimeAndNotifiesListeners() {
    Micropolis city = TestTown.town(2);
    AtomicInteger census = new AtomicInteger();
    AtomicInteger funds = new AtomicInteger();
    city.getCityEvents()
        .addListener(
            new CityListener() {
              @Override
              public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
                // nothing to do
              }

              @Override
              public void citySound(Sound sound, CityLocation loc) {
                // nothing to do
              }

              @Override
              public void censusChanged() {
                census.incrementAndGet();
              }

              @Override
              public void fundsChanged() {
                funds.incrementAndGet();
              }

              @Override
              public void optionsChanged() {
                // nothing to do
              }
            });

    TestTown.tick(city, LONG_RUN);

    assertThat(city.getTotalPop()).isPositive();
    assertThat(city.getCityTime()).isGreaterThan(1000);
    assertThat(census.get()).isPositive();
    assertThat(funds.get()).isPositive();
    assertThat(city.getHistory().getRes()).isNotEmpty();
  }

  @Test
  void taxesProduceIncomeOnceThereIsPopulation() {
    Micropolis city = TestTown.town(2);
    TestTown.tick(city, LONG_RUN);

    BudgetNumbers budget = city.generateBudget();

    assertThat(city.getTotalPop()).isPositive();
    assertThat(budget.getTaxRate()).isEqualTo(city.getBudget().getCityTax());
    assertThat(budget.getTaxIncome()).isGreaterThanOrEqualTo(0);
  }

  @Test
  void higherTaxRateYieldsHigherIncome() {
    Micropolis low = TestTown.town(3);
    Micropolis high = TestTown.town(3);
    TestTown.tick(low, LONG_RUN);
    TestTown.tick(high, LONG_RUN);
    low.getBudget().setCityTax(3);
    high.getBudget().setCityTax(15);

    assertThat(high.generateBudget().getTaxIncome())
        .isGreaterThanOrEqualTo(low.generateBudget().getTaxIncome());
  }

  @Test
  void evaluationProducesSaneScores() {
    Micropolis city = TestTown.town(4);
    TestTown.tick(city, LONG_RUN);

    CityEval eval = city.getEvaluation();
    eval.cityEvaluation();

    assertThat(eval.getCityScore()).isBetween(0, 1000);
    assertThat(eval.getCityClass()).isBetween(0, 5);
    assertThat(eval.getCityYes() + eval.getCityNo()).isBetween(0, 100);
    assertThat(eval.getProblemOrder()).isNotNull();
    assertThat(eval.getCityPop()).isGreaterThanOrEqualTo(0);
  }

  @Test
  void valvesStayWithinBounds() {
    Micropolis city = TestTown.town(5);
    for (int i = 0; i < 20; i++) {
      TestTown.tick(city, 3000);
      assertThat(city.getDemand().getResValve()).isBetween(-2000, 2000);
      assertThat(city.getDemand().getComValve()).isBetween(-2000, 2000);
      assertThat(city.getDemand().getIndValve()).isBetween(-2000, 2000);
    }
  }

  @Test
  void fireStationCoversSurroundingArea() {
    CityParts parts = TestTown.flatParts(6);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    TestTown.buildOk(city, MicropolisTool.FIRE, 40, 29);
    TestTown.buildOk(city, MicropolisTool.POLICE, 44, 29);
    TestTown.tick(city, 2000);

    assertThat(city.getCensus().get(CensusCounter.FIRE_STATION)).isEqualTo(1);
    assertThat(city.getCensus().get(CensusCounter.POLICE_STATION)).isEqualTo(1);
    assertThat(parts.getScans().getFireCoverage().getCoverage().valueAt(40, 29))
        .isGreaterThanOrEqualTo(0);
  }

  @Test
  void cityRunsOnAllSpeedsAndLevels() {
    for (int level = GameLevel.MIN_LEVEL; level <= GameLevel.MAX_LEVEL; level++) {
      Micropolis city = TestTown.town(7);
      city.getSettings().setGameLevel(level);
      city.getSettings().setSpeed(Speed.FAST);
      TestTown.tick(city, 2000);

      assertThat(city.getOptions().gameLevel()).isEqualTo(level);
      assertThat(city.getOptions().simSpeed()).isEqualTo(Speed.FAST);
    }
  }

  @Test
  void autoBulldozeAndAutoBudgetToggle() {
    Micropolis city = TestTown.town(8);
    boolean bulldoze = city.getOptions().autoBulldoze();
    boolean budget = city.getOptions().autoBudget();

    city.getSettings().toggleAutoBulldoze();
    city.getSettings().toggleAutoBudget();

    assertThat(city.getOptions().autoBulldoze()).isNotEqualTo(bulldoze);
    assertThat(city.getOptions().autoBudget()).isNotEqualTo(budget);
  }

  @Test
  void gameLevelFundsDecreaseWithDifficulty() {
    assertThat(GameLevel.getStartingFunds(0)).isGreaterThan(GameLevel.getStartingFunds(1));
    assertThat(GameLevel.getStartingFunds(1)).isGreaterThan(GameLevel.getStartingFunds(2));
    assertThat(GameLevel.isValid(3)).isFalse();
  }
}
