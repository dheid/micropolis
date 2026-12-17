package micropolisj.presentation.window;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FOUNDATION;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.GamePackages.SUBSYSTEMS;
import static micropolisj.testing.GamePackages.VIEWS;
import static micropolisj.testing.GamePackages.WINDOW;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * The layers of the front end (docs/ARCHITECTURE.md), checked in every build: subsystems, views and
 * window use only the layers below them. Their Gradle modules enforce the same order when
 * compiling; this rule also fails on a class of the front end that is in none of the layers.
 */
class FrontEndLayersArchitectureTest {

  private static final String SUBSYSTEMS_LAYER = "Subsystems";
  private static final String VIEWS_LAYER = "Views";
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
          .layer(VIEWS_LAYER)
          .definedBy(VIEWS)
          .layer(WINDOW_LAYER)
          .definedBy(WINDOW)
          .whereLayer(WINDOW_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(VIEWS_LAYER)
          .mayOnlyBeAccessedByLayers(WINDOW_LAYER)
          .whereLayer(SUBSYSTEMS_LAYER)
          .mayOnlyBeAccessedByLayers(VIEWS_LAYER, WINDOW_LAYER)
          .because("drawing, sound and input must serve every view without knowing one");

  @Test
  void frontEndIsLayered() {
    assertThat(violationsOf(FRONT_END_IS_LAYERED))
        .as(FRONT_END_IS_LAYERED.getDescription())
        .isEmpty();
  }
}
