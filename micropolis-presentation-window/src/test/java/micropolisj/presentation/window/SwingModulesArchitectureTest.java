package micropolisj.presentation.window;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static micropolisj.testing.GamePackages.VIEWS;
import static micropolisj.testing.GamePackages.WINDOW;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Keeps toolkit-free logic out of the Swing views and window: it belongs in the client, so that an
 * Android front end can use it instead of rewriting it. The subsystems are not covered, because
 * their toolkit-free helpers serve their own drawing. Synthetic classes, such as the switch
 * tables\n * of the compiler, belong to the class that declares them.
 */
class SwingModulesArchitectureTest {

  /**
   * The APIs a class of the Swing modules is bound to; Android has none of them. The Compose panels
   * are Swing hosts ({@code ComposePanel}), so the classes that wire them are platform code too.
   */
  private static final List<String> PLATFORM_APIS =
      List.of(
          "java.awt..",
          "javax.swing..",
          "javax.sound..",
          "javax.imageio..",
          "javax.accessibility..",
          "java.util.prefs..",
          "com.formdev.flatlaf..",
          "micropolisj.presentation.compose..");

  private static final ArchRule SWING_MODULES_HOLD_ONLY_PLATFORM_CODE =
      classes()
          .that()
          .resideInAnyPackage(VIEWS, WINDOW)
          .and()
          .doNotHaveSimpleName("package-info")
          .and()
          .doNotHaveSimpleName("module-info")
          .and()
          .doNotHaveModifier(JavaModifier.SYNTHETIC)
          .should(new PlatformDependency(PLATFORM_APIS, List.of(VIEWS, WINDOW)))
          .because(
              "toolkit-free front-end logic belongs in the client, which every front end shares");

  @Test
  void swingModulesHoldOnlyPlatformCode() {
    assertThat(violationsOf(SWING_MODULES_HOLD_ONLY_PLATFORM_CODE))
        .as(SWING_MODULES_HOLD_ONLY_PLATFORM_CODE.getDescription())
        .isEmpty();
  }
}
