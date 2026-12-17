package micropolisj;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.COMPOSE;
import static micropolisj.testing.GamePackages.FOUNDATION;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.PAINTER;
import static micropolisj.testing.GamePackages.PLAYTEST;
import static micropolisj.testing.GamePackages.PRESENTATION;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.GamePackages.SUBSYSTEMS;
import static micropolisj.testing.GamePackages.VIEWS;
import static micropolisj.testing.GamePackages.WINDOW;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * The layers of the whole game, checked in the distribution module, because only there all modules
 * are on the class path: foundation, gameplay, subsystem and presentation, each named by its
 * package and its Gradle module. The layers inside the simulation are checked by {@code
 * micropolisj.gameplay.SimulationLayersArchitectureTest}, those inside the front end by {@code
 * micropolisj.presentation.window.FrontEndLayersArchitectureTest}.
 */
class LayersArchitectureTest {

  private static final String FOUNDATION_LAYER = "Foundation";
  private static final String GAMEPLAY_LAYER = "Gameplay";
  private static final String SUBSYSTEM_LAYER = "Subsystem";
  private static final String PRESENTATION_LAYER = "Presentation";
  private static final String LAUNCHER_LAYER = "Launcher";
  private static final String FRONT_END_LAYER = "Front end";
  private static final String CLIENT_LAYER = "Client";
  private static final String PLAYTEST_LAYER = "Playtest";
  private static final String PAINTER_LAYER = "Painter";
  private static final String COMPOSE_LAYER = "Compose";

  private static final ArchRule EVERY_PACKAGE_NAMES_ITS_LAYER =
      classes()
          .that()
          .doNotHaveFullyQualifiedName("micropolisj.Micropolis")
          .and()
          .doNotHaveFullyQualifiedName("micropolisj.package-info")
          .should()
          .resideInAnyPackage(FOUNDATION, SIMULATION, SUBSYSTEMS, PRESENTATION)
          .because("the package of a class names its layer");

  private static final ArchRule EVERY_CLASS_LIVES_IN_THE_MODULE_OF_ITS_LAYER =
      classes()
          .should(new InModuleOfItsLayer())
          .because("the compiler keeps the layers apart only between modules");

  /**
   * The simulation and the subsystems of the front end (drawing, sound) do not know each other and
   * build only on the foundation, so that drawing cannot reach into the rules of the game, and the
   * simulation can be tested headless and driven by another front end or a simulation runner.
   */
  private static final ArchRule LAYERS_DEPEND_DOWNWARDS_ONLY =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .layer(FOUNDATION_LAYER)
          .definedBy(FOUNDATION)
          .layer(GAMEPLAY_LAYER)
          .definedBy(SIMULATION)
          .layer(SUBSYSTEM_LAYER)
          .definedBy(SUBSYSTEMS)
          .layer(PRESENTATION_LAYER)
          .definedBy(PRESENTATION, LAUNCHER)
          .whereLayer(FOUNDATION_LAYER)
          .mayNotAccessAnyLayer()
          .whereLayer(GAMEPLAY_LAYER)
          .mayOnlyAccessLayers(FOUNDATION_LAYER)
          .whereLayer(SUBSYSTEM_LAYER)
          .mayOnlyAccessLayers(FOUNDATION_LAYER)
          .whereLayer(PRESENTATION_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .because("the simulation knows nothing about how it is shown");

  /** Inside the presentation, dependencies point from the launcher down, never back. */
  private static final ArchRule PRESENTATION_DEPENDS_DOWNWARDS_ONLY =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .layer(LAUNCHER_LAYER)
          .definedBy(LAUNCHER)
          .layer(FRONT_END_LAYER)
          .definedBy(WINDOW, VIEWS)
          .layer(SUBSYSTEM_LAYER)
          .definedBy(SUBSYSTEMS)
          .layer(CLIENT_LAYER)
          .definedBy(CLIENT)
          .layer(PLAYTEST_LAYER)
          .definedBy(PLAYTEST)
          .layer(PAINTER_LAYER)
          .definedBy(PAINTER)
          .layer(COMPOSE_LAYER)
          .definedBy(COMPOSE)
          .whereLayer(PAINTER_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(COMPOSE_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, FRONT_END_LAYER)
          .whereLayer(PLAYTEST_LAYER)
          .mayOnlyBeAccessedByLayers(PAINTER_LAYER)
          .whereLayer(LAUNCHER_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(FRONT_END_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, PAINTER_LAYER)
          .whereLayer(SUBSYSTEM_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, FRONT_END_LAYER, PAINTER_LAYER)
          .whereLayer(CLIENT_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, FRONT_END_LAYER, PAINTER_LAYER, COMPOSE_LAYER)
          .because("a front end must be replaceable without touching what it builds on");

  @Test
  void everyPackageNamesItsLayer() {
    assertThat(violationsOf(EVERY_PACKAGE_NAMES_ITS_LAYER))
        .as(EVERY_PACKAGE_NAMES_ITS_LAYER.getDescription())
        .isEmpty();
  }

  @Test
  void everyClassLivesInTheModuleOfItsLayer() {
    assertThat(violationsOf(EVERY_CLASS_LIVES_IN_THE_MODULE_OF_ITS_LAYER))
        .as(EVERY_CLASS_LIVES_IN_THE_MODULE_OF_ITS_LAYER.getDescription())
        .isEmpty();
  }

  @Test
  void layersDependDownwardsOnly() {
    assertThat(violationsOf(LAYERS_DEPEND_DOWNWARDS_ONLY))
        .as(LAYERS_DEPEND_DOWNWARDS_ONLY.getDescription())
        .isEmpty();
  }

  @Test
  void presentationDependsDownwardsOnly() {
    assertThat(violationsOf(PRESENTATION_DEPENDS_DOWNWARDS_ONLY))
        .as(PRESENTATION_DEPENDS_DOWNWARDS_ONLY.getDescription())
        .isEmpty();
  }
}
