package micropolisj;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FOUNDATION;
import static micropolisj.testing.GamePackages.PRESENTATION_TOOLKITS;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The modules that Android will build (foundation, gameplay and client) must not depend on JDK or
 * toolkit APIs that Android does not have at all. The compiler already rejects newer Java language
 * levels; this rule covers the platform APIs, so that a violation breaks the build here instead of
 * the D8 build of an Android app.
 */
class AndroidApiArchitectureTest {

  /** Preferences and the system logger are not on Android; the client uses its own adapters. */
  private static final List<String> JDK_PACKAGES_ANDROID_LACKS = List.of("java.util.prefs..");

  /** The nested logger types of {@code System}, which Android does not have. */
  private static final DescribedPredicate<JavaClass> SYSTEM_LOGGER_TYPES =
      DescribedPredicate.describe(
          "java.lang.System$Logger or java.lang.System$LoggerFinder",
          javaClass ->
              javaClass
                  .getName()
                  .matches(
                      "java\\.lang\\.System\\$LoggerFinder.*|java\\.lang\\.System\\$Logger(\\$.*)?"));

  private static final ArchRule ANDROID_MODULES_USE_NO_MISSING_APIS =
      noClasses()
          .that()
          .resideInAnyPackage(FOUNDATION, SIMULATION, CLIENT)
          .should()
          .dependOnClassesThat(resideInAnyPackage(missingPackages()).or(SYSTEM_LOGGER_TYPES))
          .because(
              "Android has no java.util.prefs, no System.Logger and no AWT, Swing, sound or image"
                  + " I/O, so the engine and the client must not depend on them");

  @Test
  void androidModulesUseNoMissingApis() {
    assertThat(violationsOf(ANDROID_MODULES_USE_NO_MISSING_APIS))
        .as(ANDROID_MODULES_USE_NO_MISSING_APIS.getDescription())
        .isEmpty();
  }

  private static String[] missingPackages() {
    return Stream.concat(JDK_PACKAGES_ANDROID_LACKS.stream(), PRESENTATION_TOOLKITS.stream())
        .toArray(String[]::new);
  }
}
