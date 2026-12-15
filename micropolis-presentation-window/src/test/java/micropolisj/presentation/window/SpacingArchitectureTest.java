package micropolisj.presentation.window;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.GamePackages.FRONT_END;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import java.awt.Insets;
import javax.swing.BorderFactory;
import org.junit.jupiter.api.Test;

/** Fixed distances follow the interface size (AGENTS.md section 6.3). */
class SpacingArchitectureTest {

  /** A distance given in plain pixels stays small when the interface is enlarged. */
  private static final ArchRule FIXED_SPACING_GROWS_WITH_THE_INTERFACE =
      noClasses()
          .that()
          .resideInAnyPackage(FRONT_END.toArray(String[]::new))
          .and()
          .doNotHaveFullyQualifiedName("micropolisj.subsystem.platform.Spacing")
          .should()
          .callConstructor(Insets.class, int.class, int.class, int.class, int.class)
          .orShould()
          .callMethod(
              BorderFactory.class, "createEmptyBorder", int.class, int.class, int.class, int.class)
          .because("Spacing enlarges them with the interface size");

  @Test
  void fixedSpacingGrowsWithTheInterface() {
    assertThat(violationsOf(FIXED_SPACING_GROWS_WITH_THE_INTERFACE))
        .as(FIXED_SPACING_GROWS_WITH_THE_INTERFACE.getDescription())
        .isEmpty();
  }
}
