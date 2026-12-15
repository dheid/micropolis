package micropolisj.presentation.window;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FOUNDATION;
import static micropolisj.testing.GamePackages.FRONT_END_SUBSYSTEMS;
import static micropolisj.testing.GamePackages.FRONT_END_VIEWS;
import static micropolisj.testing.GamePackages.FRONT_END_WINDOW;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * The layers of the front end (docs/ARCHITECTURE.md), checked in every build: subsystems, views and
 * window use only the layers below them. Their Maven modules enforce the same order when compiling;
 * this rule also makes every new package of the front end join a layer, so that it lands in the
 * right module.
 */
class FrontEndLayersArchitectureTest {

  private static final String SUBSYSTEMS_LAYER = "Subsystems";
  private static final String VIEWS_LAYER = "Views";
  private static final String WINDOW_LAYER = "Window";

  /** The launcher, the client and the simulation lie outside the front end. */
  private static final ArchRule FRONT_END_IS_LAYERED =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .ensureAllClassesAreContainedInArchitectureIgnoring(
              LAUNCHER, CLIENT, SIMULATION, FOUNDATION)
          .layer(SUBSYSTEMS_LAYER)
          .definedBy(FRONT_END_SUBSYSTEMS.toArray(String[]::new))
          .layer(VIEWS_LAYER)
          .definedBy(FRONT_END_VIEWS.toArray(String[]::new))
          .layer(WINDOW_LAYER)
          .definedBy(FRONT_END_WINDOW.toArray(String[]::new))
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
