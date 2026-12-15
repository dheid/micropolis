package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.ListResourceBundle;
import java.util.Optional;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class DisplayRequirementTest {

  private static final ResourceBundle TEXTS =
      new ListResourceBundle() {
        @Override
        protected Object[][] getContents() {
          return new Object[][] {{"display.required", "A desktop is needed."}};
        }
      };

  @Test
  void explainsTheMissingDisplayWhenHeadless() {
    assertThat(new DisplayRequirement(/* headless= */ true, TEXTS).unmetMessage())
        .contains("A desktop is needed.");
  }

  @Test
  void asksForNothingWhenADisplayExists() {
    assertThat(new DisplayRequirement(/* headless= */ false, TEXTS).unmetMessage())
        .isEqualTo(Optional.empty());
  }

  @Test
  void exitsWithANonZeroCodeWithoutADisplay() {
    List<Integer> exits = new ArrayList<>();

    new DisplayRequirement(/* headless= */ true, TEXTS).exitUnlessMet(exits::add);

    assertThat(exits).containsExactly(DisplayRequirement.EXIT_CODE_WITHOUT_DISPLAY);
  }

  @Test
  void doesNotExitWithADisplay() {
    List<Integer> exits = new ArrayList<>();

    new DisplayRequirement(/* headless= */ false, TEXTS).exitUnlessMet(exits::add);

    assertThat(exits).isEmpty();
  }
}
