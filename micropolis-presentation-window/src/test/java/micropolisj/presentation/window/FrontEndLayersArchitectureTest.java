package micropolisj.presentation.window;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FOUNDATION;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.GamePackages.SUBSYSTEMS;
import static micropolisj.testing.GamePackages.WINDOW;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * The layers of the front end (docs/ARCHITECTURE.md), checked in every build: the window uses the
 * subsystems, never the other way round. Both live in the window module, so only this rule keeps
 * the order; it also fails on a class of the front end that is in none of the layers.
 */
class FrontEndLayersArchitectureTest {

  private static final String SUBSYSTEMS_LAYER = "Subsystems";
  private static final String WINDOW_LAYER = "Window";

  /** The Compose front end, which the window module hosts on the class path (#806). */
  private static final String COMPOSE = "micropolisj.presentation.compose..";

  /** The launcher, the client, the Compose front end and the simulation lie outside the layers. */
  private static final ArchRule FRONT_END_IS_LAYERED =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .ensureAllClassesAreContainedInArchitectureIgnoring(
              LAUNCHER, CLIENT, COMPOSE, SIMULATION, FOUNDATION)
          .layer(SUBSYSTEMS_LAYER)
          .definedBy(SUBSYSTEMS)
          .layer(WINDOW_LAYER)
          .definedBy(WINDOW)
          .whereLayer(WINDOW_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(SUBSYSTEMS_LAYER)
          .mayOnlyBeAccessedByLayers(WINDOW_LAYER)
          .because("platform services and sound must serve the window without knowing it");

  @Test
  void frontEndIsLayered() {
    assertThat(violationsOf(FRONT_END_IS_LAYERED))
        .as(FRONT_END_IS_LAYERED.getDescription())
        .isEmpty();
  }
}
