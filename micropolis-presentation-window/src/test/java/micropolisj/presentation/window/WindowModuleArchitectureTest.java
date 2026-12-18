package micropolisj.presentation.window;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static micropolisj.testing.GamePackages.WINDOW;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Keeps toolkit-free logic out of the window module: it belongs in the client, so that an Android
 * front end can use it instead of rewriting it. The subsystems are not covered, because their
 * toolkit-free helpers serve their own platform services. Synthetic classes, such as the switch
 * tables of the compiler, belong to the class that declares them.
 */
class WindowModuleArchitectureTest {

  /**
   * The APIs a class of the window module is bound to; Android has none of them. The Compose panels
   * and windows are AWT hosts, so the classes that wire them are platform code too.
   */
  private static final List<String> PLATFORM_APIS =
      List.of(
          "java.awt..",
          "javax.sound..",
          "javax.imageio..",
          "javax.accessibility..",
          "java.util.prefs..",
          "micropolisj.presentation.compose..");

  private static final ArchRule WINDOW_MODULE_HOLDS_ONLY_PLATFORM_CODE =
      classes()
          .that()
          .resideInAPackage(WINDOW)
          .and()
          .doNotHaveSimpleName("package-info")
          .and()
          .doNotHaveSimpleName("module-info")
          .and()
          .doNotHaveModifier(JavaModifier.SYNTHETIC)
          .should(new PlatformDependency(PLATFORM_APIS, List.of(WINDOW)))
          .because(
              "toolkit-free front-end logic belongs in the client, which every front end shares");

  @Test
  void windowModuleHoldsOnlyPlatformCode() {
    assertThat(violationsOf(WINDOW_MODULE_HOLDS_ONLY_PLATFORM_CODE))
        .as(WINDOW_MODULE_HOLDS_ONLY_PLATFORM_CODE.getDescription())
        .isEmpty();
  }
}
