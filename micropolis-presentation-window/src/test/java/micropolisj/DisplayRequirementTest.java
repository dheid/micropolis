package micropolisj;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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
  void endsWithANonZeroExitCodeWithoutADisplay() {
    PrintStream sink = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);

    assertThat(new DisplayRequirement(/* headless= */ true, TEXTS).reportMissingDisplayTo(sink))
        .isNotZero();
  }

  @Test
  void printsTheSentenceToTheErrorOutput() {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    PrintStream sink = new PrintStream(bytes, true, StandardCharsets.UTF_8);

    new DisplayRequirement(/* headless= */ true, TEXTS).reportMissingDisplayTo(sink);

    assertThat(bytes.toString(StandardCharsets.UTF_8)).contains("A desktop is needed.");
  }

  @Test
  void keepsTheExitCodeZeroWithADisplay() {
    PrintStream sink = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);

    assertThat(new DisplayRequirement(/* headless= */ false, TEXTS).reportMissingDisplayTo(sink))
        .isZero();
  }
}
