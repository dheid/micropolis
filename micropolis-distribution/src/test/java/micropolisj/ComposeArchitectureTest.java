package micropolisj;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.GamePackages.COMPOSE;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * Rules for the Compose module, checked in the distribution module, because only there the module
 * and all others are on the class path.
 */
class ComposeArchitectureTest {

  private static final ArchRule KOTLIN_STAYS_IN_THE_COMPOSE_PACKAGE =
      classes()
          .that()
          .areAnnotatedWith("kotlin.Metadata")
          .should()
          .resideInAPackage(COMPOSE)
          .because("Kotlin is used only where Compose requires it");

  /**
   * Compose draws the interface; its dialogs and panels are Swing hosts, so only the Compose module
   * touches Swing, and FlatLaf, the look of the Swing controls, is gone (#842).
   */
  private static final ArchRule ONLY_COMPOSE_HOSTS_SWING =
      noClasses()
          .that()
          .resideOutsideOfPackage(COMPOSE)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("javax.swing..", "com.formdev..")
          .because("Compose replaced Swing and FlatLaf");

  @Test
  void kotlinStaysInThePackageOfTheComposeModule() {
    assertThat(violationsOf(KOTLIN_STAYS_IN_THE_COMPOSE_PACKAGE))
        .as(KOTLIN_STAYS_IN_THE_COMPOSE_PACKAGE.getDescription())
        .isEmpty();
  }

  @Test
  void onlyTheComposeModuleHostsSwing() {
    assertThat(violationsOf(ONLY_COMPOSE_HOSTS_SWING))
        .as(ONLY_COMPOSE_HOSTS_SWING.getDescription())
        .isEmpty();
  }
}
