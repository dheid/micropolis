package micropolisj;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static micropolisj.testing.GamePackages.CITY_MODEL;
import static micropolisj.testing.GamePackages.CLIENT_SLICES;
import static micropolisj.testing.GamePackages.GAMEPLAY;
import static micropolisj.testing.GamePackages.PAINTER;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.GamePackages.SIMULATION_INTERNALS;
import static micropolisj.testing.GamePackages.SIMULATION_SLICES;
import static micropolisj.testing.GamePackages.SUBSYSTEM_SLICES;
import static micropolisj.testing.GamePackages.VIEW_SLICES;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaPackage;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import java.util.regex.Pattern;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import org.junit.jupiter.api.Test;

/**
 * Rules for the subpackages of simulation and front end, checked in every build, so that the
 * grouping by topic does not erode into a tangle again.
 *
 * <p>The parent packages {@code micropolisj.gameplay} and {@code micropolisj.presentation.window}
 * are left out of the cycle checks on purpose: {@code gameplay.City} and {@code gameplay.CityParts}
 * create the parts in the subpackages, which read the views and events of the parent package back,
 * and {@code presentation.window.MainWindow} wires all parts of the front end with the controllers
 * next to it. Splitting these hubs is a refactoring of its own.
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

  /** Subsystems of the front end depend on each other in one direction only. */
  private static final ArchRule SUBSYSTEMS_ARE_FREE_OF_CYCLES =
      slices()
          .matching(SUBSYSTEM_SLICES)
          .should()
          .beFreeOfCycles()
          .because("a part of the front end must remain replaceable and testable on its own");

  /** Views depend on each other in one direction only. */
  private static final ArchRule VIEWS_ARE_FREE_OF_CYCLES =
      slices()
          .matching(VIEW_SLICES)
          .should()
          .beFreeOfCycles()
          .because("a part of the front end must remain replaceable and testable on its own");

  /**
   * Only the simulation uses its internal parts, so that their API can change with the simulation;
   * {@code module-info.java} does not export them, and this rule also covers the tests, which run
   * on the class path.
   */
  private static final ArchRule CLIENT_SUBPACKAGES_ARE_FREE_OF_CYCLES =
      slices()
          .matching(CLIENT_SLICES)
          .should()
          .beFreeOfCycles()
          .because("a part of the presentation must remain replaceable and testable on its own");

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
          .because(
              "front ends see the city only through the parts and read-only views its root hands out");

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
          .resideInAnyPackage("micropolisj.subsystem.render..", PAINTER)
          .should()
          .callMethodWhere(
              DescribedPredicate.describe(
                  "change the simulation",
                  (JavaMethodCall call) ->
                      call.getTargetOwner().getPackageName().startsWith("micropolisj.gameplay")
                          // tiles and their images: loading them changes no city
                          && !"micropolisj.foundation.map"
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
  void simulationSubpackagesAreFreeOfCycles() {
    assertThat(violationsOf(SIMULATION_SUBPACKAGES_ARE_FREE_OF_CYCLES))
        .as(SIMULATION_SUBPACKAGES_ARE_FREE_OF_CYCLES.getDescription())
        .isEmpty();
  }

  @Test
  void subsystemsAreFreeOfCycles() {
    assertThat(violationsOf(SUBSYSTEMS_ARE_FREE_OF_CYCLES))
        .as(SUBSYSTEMS_ARE_FREE_OF_CYCLES.getDescription())
        .isEmpty();
  }

  @Test
  void viewsAreFreeOfCycles() {
    assertThat(violationsOf(VIEWS_ARE_FREE_OF_CYCLES))
        .as(VIEWS_ARE_FREE_OF_CYCLES.getDescription())
        .isEmpty();
  }

  @Test
  void clientSubpackagesAreFreeOfCycles() {
    assertThat(violationsOf(CLIENT_SUBPACKAGES_ARE_FREE_OF_CYCLES))
        .as(CLIENT_SUBPACKAGES_ARE_FREE_OF_CYCLES.getDescription())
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
