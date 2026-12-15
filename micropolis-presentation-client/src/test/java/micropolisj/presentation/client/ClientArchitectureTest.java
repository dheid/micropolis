package micropolisj.presentation.client;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FRONT_END_LAUNCHER_AND_TOOLKITS;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

class ClientArchitectureTest {

  private static final ArchRule CLIENT_STAYS_TOOLKIT_FREE =
      noClasses()
          .that()
          .resideInAPackage(CLIENT)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(FRONT_END_LAUNCHER_AND_TOOLKITS.toArray(String[]::new))
          .because(
              "every front end, whatever toolkit draws it, shares the presentation without"
                  + " copying it");

  private static final ArchRule CLIENT_LOGS_WITHOUT_SYSTEM_LOGGER =
      noClasses()
          .that()
          .resideInAPackage(CLIENT)
          .should()
          .dependOnClassesThat()
          .haveFullyQualifiedName("java.lang.System$Logger")
          .because("Android has no System.Logger, so the client logs through SLF4J");

  @Test
  void clientStaysToolkitFree() {
    assertThat(violationsOf(CLIENT_STAYS_TOOLKIT_FREE))
        .as(CLIENT_STAYS_TOOLKIT_FREE.getDescription())
        .isEmpty();
  }

  @Test
  void clientLogsWithoutSystemLogger() {
    assertThat(violationsOf(CLIENT_LOGS_WITHOUT_SYSTEM_LOGGER))
        .as(CLIENT_LOGS_WITHOUT_SYSTEM_LOGGER.getDescription())
        .isEmpty();
  }
}
