package micropolisj;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noCodeUnits;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaCodeUnit;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/** Who reads a city takes the parts it reads, not the city. */
class CityPartsArchitectureTest {

  /**
   * Panels, dialogs, actions, answers and checks say which parts of a city they read by taking just
   * these; {@code GeneratedMaps} founds the cities and hands them on.
   */
  private static final ArchRule VIEWS_TAKE_PARTS_OF_A_CITY =
      noCodeUnits()
          .that()
          .areDeclaredInClassesThat(
              describe(
                  "views, actions, answers and checks",
                  type ->
                      (type.getPackageName().startsWith("micropolisj.gui.panel")
                              || type.getPackageName().startsWith("micropolisj.gui.dialog")
                              || type.getPackageName().startsWith("micropolisj.playtest.answer")
                              || type.getPackageName().startsWith("micropolisj.playtest.check")
                              || type.getSimpleName().endsWith("Actions")
                              || "MainMenuBar".equals(type.getSimpleName()))
                          && !"GeneratedMaps".equals(type.getSimpleName())))
          .should(
              ArchCondition.from(
                  describe(
                      "take the whole city",
                      (JavaCodeUnit unit) ->
                          unit.getRawParameterTypes().stream()
                              .anyMatch(type ->
                                  "micropolisj.engine.Micropolis".equals(type.getName())))));

  @Test
  void viewsTakePartsOfACity() {
    assertThat(violationsOf(VIEWS_TAKE_PARTS_OF_A_CITY))
        .as(VIEWS_TAKE_PARTS_OF_A_CITY.getDescription())
        .isEmpty();
  }
}
