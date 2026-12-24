package micropolisj.presentation.client.mod;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ModIdTest {

  @ParameterizedTest
  @ValueSource(strings = {"ab", "7-wonders", "a234567890123456789012345678901234567890"})
  void acceptsLowercaseLettersDigitsAndHyphens(String text) {
    assertThat(ModId.parse(text)).hasToString("Optional[" + text + "]");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "a",
        "-ab",
        "Ab",
        "a_b",
        "a/b",
        "..",
        "ab\n",
        "a2345678901234567890123456789012345678901"
      })
  void rejectsAnythingElse(String text) {
    assertThat(ModId.parse(text)).isEmpty();
  }

  @Test
  void cannotBeBuiltFromAnythingElse() {
    assertThatIllegalArgumentException().isThrownBy(() -> new ModId("../up"));
  }
}
