package micropolisj;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FOUNDATION;
import static micropolisj.testing.GamePackages.FRONT_END_SUBSYSTEMS;
import static micropolisj.testing.GamePackages.FRONT_END_VIEWS;
import static micropolisj.testing.GamePackages.FRONT_END_WINDOW;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.PAINTER;
import static micropolisj.testing.GamePackages.PLAYTEST;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The layers of the whole game, checked in the distribution module, because only there all modules
 * are on the class path. The layers inside the simulation are checked by {@code
 * micropolisj.gameplay.SimulationLayersArchitectureTest}, those inside the front end by {@code
 * micropolisj.presentation.window.FrontEndLayersArchitectureTest}.
 */
class LayersArchitectureTest {

  private static final String LAUNCHER_LAYER = "Launcher";
  private static final String FRONT_END_LAYER = "Front end";
  private static final String SUBSYSTEMS_LAYER = "Front end subsystems";
  private static final String CLIENT_LAYER = "Client";
  private static final String SIMULATION_LAYER = "Simulation";
  private static final String PLAYTEST_LAYER = "Playtest";
  private static final String PAINTER_LAYER = "Painter";
  private static final String FOUNDATION_LAYER = "Foundation";

  /**
   * Dependencies point from the launcher to the front end to the simulation, never back, so that
   * the simulation can be tested headless and driven by another front end or a simulation runner.
   * The simulation and the subsystems of the front end (drawing, sound) do not know each other and
   * build only on the foundation, so that drawing cannot reach into the rules of the game.
   */
  private static final ArchRule LAYERS_DEPEND_DOWNWARDS_ONLY =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .layer(LAUNCHER_LAYER)
          .definedBy(LAUNCHER)
          .layer(FRONT_END_LAYER)
          .definedBy(packagesOf(FRONT_END_WINDOW, FRONT_END_VIEWS))
          .layer(SUBSYSTEMS_LAYER)
          .definedBy(FRONT_END_SUBSYSTEMS.toArray(String[]::new))
          .layer(CLIENT_LAYER)
          .definedBy(CLIENT)
          .layer(SIMULATION_LAYER)
          .definedBy(SIMULATION)
          .layer(PLAYTEST_LAYER)
          .definedBy(PLAYTEST)
          .layer(PAINTER_LAYER)
          .definedBy(PAINTER)
          .layer(FOUNDATION_LAYER)
          .definedBy(FOUNDATION)
          .whereLayer(PAINTER_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(PLAYTEST_LAYER)
          .mayOnlyBeAccessedByLayers(PAINTER_LAYER)
          .whereLayer(LAUNCHER_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(FRONT_END_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, PAINTER_LAYER)
          .whereLayer(SUBSYSTEMS_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, FRONT_END_LAYER, PAINTER_LAYER)
          .whereLayer(SUBSYSTEMS_LAYER)
          .mayOnlyAccessLayers(FOUNDATION_LAYER)
          .whereLayer(CLIENT_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, FRONT_END_LAYER, PAINTER_LAYER)
          .whereLayer(SIMULATION_LAYER)
          .mayOnlyBeAccessedByLayers(
              LAUNCHER_LAYER, CLIENT_LAYER, FRONT_END_LAYER, PLAYTEST_LAYER, PAINTER_LAYER)
          .whereLayer(SIMULATION_LAYER)
          .mayOnlyAccessLayers(FOUNDATION_LAYER)
          .whereLayer(FOUNDATION_LAYER)
          .mayNotAccessAnyLayer()
          .because("the simulation knows nothing about how it is shown");

  private static String[] packagesOf(List<String> first, List<String> second) {
    return Stream.concat(first.stream(), second.stream()).toArray(String[]::new);
  }

  @Test
  void layersDependDownwardsOnly() {
    assertThat(violationsOf(LAYERS_DEPEND_DOWNWARDS_ONLY))
        .as(LAYERS_DEPEND_DOWNWARDS_ONLY.getDescription())
        .isEmpty();
  }
}
