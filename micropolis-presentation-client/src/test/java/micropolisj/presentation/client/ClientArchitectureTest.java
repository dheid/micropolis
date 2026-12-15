package micropolisj.presentation.client;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FRONT_END;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.PRESENTATION_TOOLKITS;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.lang.ArchRule;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ClientArchitectureTest {

  private static final ArchRule CLIENT_STAYS_TOOLKIT_FREE =
      noClasses()
          .that()
          .resideInAPackage(CLIENT)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              Stream.concat(Stream.of(FRONT_END, LAUNCHER), PRESENTATION_TOOLKITS.stream())
                  .toArray(String[]::new))
          .because(
              "every front end, whatever toolkit draws it, shares the presentation without"
                  + " copying it");

  @Test
  void clientStaysToolkitFree() {
    assertThat(violationsOf(CLIENT_STAYS_TOOLKIT_FREE))
        .as(CLIENT_STAYS_TOOLKIT_FREE.getDescription())
        .isEmpty();
  }
}
