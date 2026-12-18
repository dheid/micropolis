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

  /** Compose draws the interface, so no class touches Swing or FlatLaf, its look (#842). */
  private static final ArchRule NO_CLASS_USES_SWING =
      noClasses()
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("javax.swing..", "com.formdev..")
          .because("Compose replaced Swing and FlatLaf");

  /**
   * The game is a Compose application whose windows and dialogs are state of the composition, so no
   * class builds the AWT windows and panels that host composables in Swing (#842).
   */
  private static final ArchRule NO_CLASS_HOSTS_COMPOSE_IN_AWT =
      noClasses()
          .should()
          .dependOnClassesThat()
          .resideInAPackage("androidx.compose.ui.awt..")
          .because("the windows and dialogs of the game are those of the Compose application");

  @Test
  void kotlinStaysInThePackageOfTheComposeModule() {
    assertThat(violationsOf(KOTLIN_STAYS_IN_THE_COMPOSE_PACKAGE))
        .as(KOTLIN_STAYS_IN_THE_COMPOSE_PACKAGE.getDescription())
        .isEmpty();
  }

  @Test
  void noClassUsesSwing() {
    assertThat(violationsOf(NO_CLASS_USES_SWING))
        .as(NO_CLASS_USES_SWING.getDescription())
        .isEmpty();
  }

  @Test
  void noClassHostsComposeInAwt() {
    assertThat(violationsOf(NO_CLASS_HOSTS_COMPOSE_IN_AWT))
        .as(NO_CLASS_HOSTS_COMPOSE_IN_AWT.getDescription())
        .isEmpty();
  }
}
