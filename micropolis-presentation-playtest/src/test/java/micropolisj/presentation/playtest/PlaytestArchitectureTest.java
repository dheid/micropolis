package micropolisj.presentation.playtest;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static micropolisj.testing.GamePackages.FRONT_END;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.PLAYTEST;
import static micropolisj.testing.GamePackages.PLAYTEST_SLICES;
import static micropolisj.testing.GamePackages.PRESENTATION_TOOLKITS;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Architecture rules of the playtest adapter, checked in every build. Rules that concern the whole
 * game, such as the direction between the modules, are in {@code micropolisj.ArchitectureTest} of
 * the painter module, which sees all modules.
 */
class PlaytestArchitectureTest {

  /**
   * The playtest runs in terminals and pipelines without a display; it gets its pictures from the
   * {@code CityPainter} service, never by drawing itself.
   */
  private static final ArchRule PLAYTEST_STAYS_HEADLESS =
      noClasses()
          .that()
          .resideInAPackage(PLAYTEST)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              Stream.concat(Stream.of(FRONT_END, LAUNCHER), PRESENTATION_TOOLKITS.stream())
                  .toArray(String[]::new))
          .because(
              "the playtest must run without display, sound or input devices and get its pictures"
                  + " through the CityPainter service");

  /** Subpackages of the playtest depend on each other in one direction only. */
  private static final ArchRule PLAYTEST_SUBPACKAGES_ARE_FREE_OF_CYCLES =
      slices()
          .matching(PLAYTEST_SLICES)
          .should()
          .beFreeOfCycles()
          .because("commands, checks, answers and reports must remain understandable on their own");

  @Test
  void playtestStaysHeadless() {
    assertThat(violationsOf(PLAYTEST_STAYS_HEADLESS))
        .as(PLAYTEST_STAYS_HEADLESS.getDescription())
        .isEmpty();
  }

  @Test
  void playtestSubpackagesAreFreeOfCycles() {
    assertThat(violationsOf(PLAYTEST_SUBPACKAGES_ARE_FREE_OF_CYCLES))
        .as(PLAYTEST_SUBPACKAGES_ARE_FREE_OF_CYCLES.getDescription())
        .isEmpty();
  }
}
