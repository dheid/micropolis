package micropolisj;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static micropolisj.testing.GamePackages.CITY_MODEL;
import static micropolisj.testing.GamePackages.FRONT_END_SLICES;
import static micropolisj.testing.GamePackages.GAMEPLAY;
import static micropolisj.testing.GamePackages.PLAYTEST_SLICES;
import static micropolisj.testing.GamePackages.SIMULATION_SLICES;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * Rules for the subpackages of simulation and front end, checked in every build, so that the
 * grouping by topic does not erode into a tangle again.
 *
 * <p>The parent packages {@code micropolisj.engine} and {@code micropolisj.gui} are left out of the
 * cycle checks on purpose: {@code engine.Micropolis} is the city that tools and the evaluation act
 * on and that calls them back, and {@code gui.MainWindow} wires all parts of the front end with the
 * controllers next to it. Splitting these hubs is a refactoring of its own.
 */
class PackageStructureTest {

  /** Subpackages of the simulation depend on each other in one direction only. */
  private static final ArchRule SIMULATION_SUBPACKAGES_ARE_FREE_OF_CYCLES =
      slices()
          .matching(SIMULATION_SLICES)
          .should()
          .beFreeOfCycles()
          .because("a topic of the simulation must remain understandable and testable on its own");

  /** Subpackages of the front end depend on each other in one direction only. */
  private static final ArchRule FRONT_END_SUBPACKAGES_ARE_FREE_OF_CYCLES =
      slices()
          .matching(FRONT_END_SLICES)
          .should()
          .beFreeOfCycles()
          .because("a part of the front end must remain replaceable and testable on its own");

  /** Subpackages of the playtest depend on each other in one direction only. */
  private static final ArchRule PLAYTEST_SUBPACKAGES_ARE_FREE_OF_CYCLES =
      slices()
          .matching(PLAYTEST_SLICES)
          .should()
          .beFreeOfCycles()
          .because("commands, checks, answers and reports must remain understandable on their own");

  /**
   * The city model knows nothing of the rules that change it, so that it can be saved, loaded and
   * shown without running the simulation, for example by a replay or a simulation runner.
   */
  private static final ArchRule CITY_MODEL_IGNORES_GAMEPLAY =
      noClasses()
          .that()
          .resideInAnyPackage(CITY_MODEL.toArray(String[]::new))
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(GAMEPLAY.toArray(String[]::new))
          .because("the state of a city must not depend on the rules that change it");

  @Test
  void simulationSubpackagesAreFreeOfCycles() {
    assertThat(violationsOf(SIMULATION_SUBPACKAGES_ARE_FREE_OF_CYCLES))
        .as(SIMULATION_SUBPACKAGES_ARE_FREE_OF_CYCLES.getDescription())
        .isEmpty();
  }

  @Test
  void frontEndSubpackagesAreFreeOfCycles() {
    assertThat(violationsOf(FRONT_END_SUBPACKAGES_ARE_FREE_OF_CYCLES))
        .as(FRONT_END_SUBPACKAGES_ARE_FREE_OF_CYCLES.getDescription())
        .isEmpty();
  }

  @Test
  void playtestSubpackagesAreFreeOfCycles() {
    assertThat(violationsOf(PLAYTEST_SUBPACKAGES_ARE_FREE_OF_CYCLES))
        .as(PLAYTEST_SUBPACKAGES_ARE_FREE_OF_CYCLES.getDescription())
        .isEmpty();
  }

  @Test
  void cityModelIgnoresGameplay() {
    assertThat(violationsOf(CITY_MODEL_IGNORES_GAMEPLAY))
        .as(CITY_MODEL_IGNORES_GAMEPLAY.getDescription())
        .isEmpty();
  }
}
