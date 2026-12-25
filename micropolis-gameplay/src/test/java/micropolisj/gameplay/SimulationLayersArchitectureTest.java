package micropolisj.gameplay;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static micropolisj.testing.GamePackages.CITY_MODEL;
import static micropolisj.testing.GamePackages.FOUNDATION;
import static micropolisj.testing.GamePackages.SIMULATION_RULES;
import static micropolisj.testing.GamePackages.SIMULATION_SERVICES;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * The layers of the simulation (docs/ARCHITECTURE.md), checked in every build: the subpackages of
 * the engine use only the layers below them, so that the state of a city can be read without its
 * rules and a rule can change without touching what it builds on.
 */
class SimulationLayersArchitectureTest {

  private static final String CITY_MODEL_LAYER = "City model";
  private static final String SERVICES_LAYER = "Simulation services";
  private static final String RULES_LAYER = "Simulation rules";

  /**
   * The parent package is the hub that wires the layers, and {@code build}, {@code checkpoint},
   * {@code move}, {@code replay} and {@code simulation} are ports that only front ends use, so they
   * belong to no layer; every other package of the engine must join one. The foundation lies below
   * all of them, and {@code ArchitectureTest} keeps it free of the simulation.
   */
  private static final ArchRule SIMULATION_IS_LAYERED =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .ensureAllClassesAreContainedInArchitectureIgnoring(
              FOUNDATION,
              "micropolisj.gameplay",
              "micropolisj.gameplay.build..",
              "micropolisj.gameplay.checkpoint..",
              "micropolisj.gameplay.move..",
              "micropolisj.gameplay.replay..",
              "micropolisj.gameplay.simulation..")
          .layer(CITY_MODEL_LAYER)
          .definedBy(CITY_MODEL.toArray(String[]::new))
          .layer(SERVICES_LAYER)
          .definedBy(SIMULATION_SERVICES.toArray(String[]::new))
          .layer(RULES_LAYER)
          .definedBy(SIMULATION_RULES.toArray(String[]::new))
          .whereLayer(RULES_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(SERVICES_LAYER)
          .mayOnlyBeAccessedByLayers(RULES_LAYER)
          .whereLayer(CITY_MODEL_LAYER)
          .mayOnlyBeAccessedByLayers(SERVICES_LAYER, RULES_LAYER)
          .because("the state of a city must not depend on what measures or changes it");

  @Test
  void simulationIsLayered() {
    assertThat(violationsOf(SIMULATION_IS_LAYERED))
        .as(SIMULATION_IS_LAYERED.getDescription())
        .isEmpty();
  }
}
