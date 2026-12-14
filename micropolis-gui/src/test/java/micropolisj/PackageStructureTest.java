package micropolisj;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static micropolisj.testing.GamePackages.CITY_MODEL;
import static micropolisj.testing.GamePackages.FRONT_END_SLICES;
import static micropolisj.testing.GamePackages.GAMEPLAY;
import static micropolisj.testing.GamePackages.PAINTER;
import static micropolisj.testing.GamePackages.PLAYTEST_SLICES;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.GamePackages.SIMULATION_INTERNALS;
import static micropolisj.testing.GamePackages.SIMULATION_SLICES;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaPackage;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import java.util.regex.Pattern;
import micropolisj.engine.CityMap;
import micropolisj.engine.CityParts;
import micropolisj.engine.Micropolis;
import org.junit.jupiter.api.Test;

/**
 * Rules for the subpackages of simulation and front end, checked in every build, so that the
 * grouping by topic does not erode into a tangle again.
 *
 * <p>The parent packages {@code micropolisj.engine} and {@code micropolisj.gui} are left out of the
 * cycle checks on purpose: {@code engine.Micropolis} and {@code engine.CityParts} create the parts
 * in the subpackages, which read the views and events of the parent package back, and {@code
 * gui.MainWindow} wires all parts of the front end with the controllers next to it. Splitting these
 * hubs is a refactoring of its own.
 */
class PackageStructureTest {

  /** How the names of the methods of the simulation that change something start. */
  private static final Pattern CHANGING_METHOD =
      Pattern.compile("(set|spend|load|start|save|animate|scan|generate|make)\\w*");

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
   * Only the simulation uses its internal parts, so that their API can change with the simulation;
   * {@code module-info.java} does not export them, and this rule also covers the tests, which run
   * on the class path.
   */
  private static final ArchRule SIMULATION_INTERNALS_STAY_INSIDE =
      noClasses()
          .that()
          .resideOutsideOfPackage(SIMULATION)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(SIMULATION_INTERNALS.toArray(String[]::new))
          .orShould()
          .dependOnClassesThat()
          .belongToAnyOf(CityParts.class)
          .because("front ends see the city only through its facade and read-only views");

  /** More classes than this in one package hide its topic; split it into subpackages then. */
  private static final int MAX_CLASSES_PER_PACKAGE = 30;

  /** Every package stays small enough to be read as one topic. */
  private static final ArchRule PACKAGES_STAY_SMALL =
      classes()
          .should(
              ArchCondition.from(
                  DescribedPredicate.describe(
                      "reside in a package of at most " + MAX_CLASSES_PER_PACKAGE + " classes",
                      (JavaClass type) ->
                          classCount(type.getPackage()) <= MAX_CLASSES_PER_PACKAGE)))
          .because("a package with many classes has no recognizable topic and couples too much");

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

  /** The map generator works on the map and tools on their target, not on the whole city. */
  private static final ArchRule GENERATION_AND_TOOLS_WORK_ON_PARTS =
      noClasses()
          .that()
          .resideInAnyPackage("micropolisj.engine.generation..", "micropolisj.engine.tool..")
          .should()
          .dependOnClassesThat()
          .belongToAnyOf(Micropolis.class)
          .because("they must not advance the city or start disasters");

  /** Front ends read tiles; only the simulation and its tools change them. */
  private static final ArchRule ONLY_THE_SIMULATION_WRITES_TILES =
      noClasses()
          .that()
          .resideOutsideOfPackage(SIMULATION)
          .should()
          .callMethod(CityMap.class, "setTile", int.class, int.class, char.class)
          .orShould()
          .callMethod(CityMap.class, "setTilePower", int.class, int.class, boolean.class)
          .orShould()
          .callMethod(CityMap.class, "getTiles")
          .because("a player changes the map with tools, which charge for it");

  /** Drawing reads the city; what it shows must not depend on who is looking. */
  private static final ArchRule DRAWING_CHANGES_NOTHING =
      noClasses()
          .that()
          .resideInAnyPackage("micropolisj.gui.render..", PAINTER)
          .should()
          .callMethodWhere(
              DescribedPredicate.describe(
                  "change the simulation",
                  (JavaMethodCall call) ->
                      call.getTargetOwner().getPackageName().startsWith("micropolisj.engine")
                          // tiles and their images: loading them changes no city
                          && !"micropolisj.engine.map"
                              .equals(call.getTargetOwner().getPackageName())
                          && CHANGING_METHOD.matcher(call.getName()).matches()))
          .because("rendering reads state and never mutates it");

  @Test
  void onlyTheSimulationWritesTiles() {
    assertThat(violationsOf(ONLY_THE_SIMULATION_WRITES_TILES))
        .as(ONLY_THE_SIMULATION_WRITES_TILES.getDescription())
        .isEmpty();
  }

  @Test
  void drawingChangesNothing() {
    assertThat(violationsOf(DRAWING_CHANGES_NOTHING))
        .as(DRAWING_CHANGES_NOTHING.getDescription())
        .isEmpty();
  }

  @Test
  void generationAndToolsWorkOnParts() {
    assertThat(violationsOf(GENERATION_AND_TOOLS_WORK_ON_PARTS))
        .as(GENERATION_AND_TOOLS_WORK_ON_PARTS.getDescription())
        .isEmpty();
  }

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
  void simulationInternalsStayInside() {
    assertThat(violationsOf(SIMULATION_INTERNALS_STAY_INSIDE))
        .as(SIMULATION_INTERNALS_STAY_INSIDE.getDescription())
        .isEmpty();
  }

  @Test
  void packagesStaySmall() {
    assertThat(violationsOf(PACKAGES_STAY_SMALL))
        .as(PACKAGES_STAY_SMALL.getDescription())
        .isEmpty();
  }

  @Test
  void cityModelIgnoresGameplay() {
    assertThat(violationsOf(CITY_MODEL_IGNORES_GAMEPLAY))
        .as(CITY_MODEL_IGNORES_GAMEPLAY.getDescription())
        .isEmpty();
  }

  /** The classes and interfaces declared in their own file, without package-info. */
  private static long classCount(JavaPackage javaPackage) {
    return javaPackage.getClasses().stream()
        .filter(JavaClass::isTopLevelClass)
        .filter(type -> !type.isArray())
        .filter(type -> !"package-info".equals(type.getSimpleName()))
        .count();
  }
}
