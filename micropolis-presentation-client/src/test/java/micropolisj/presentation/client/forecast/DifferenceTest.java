package micropolisj.presentation.client.forecast;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class DifferenceTest {

  @Test
  void isClearWhereAllAgreeOnMore() {
    assertThat(Difference.among(9, 3, 12, 5, 8)).isEqualTo(new Difference(8, /* clear= */ true));
  }

  @Test
  void isClearWhereAllAgreeOnLess() {
    assertThat(Difference.among(-9, -3, -12, -5, -8))
        .isEqualTo(new Difference(-8, /* clear= */ true));
  }

  @Test
  void isNotClearWhereOneDisagrees() {
    assertThat(Difference.among(-3, 5, 8, 9, 12)).isEqualTo(new Difference(8, /* clear= */ false));
  }

  @Test
  void isNotClearWhereOneSeesNoChange() {
    assertThat(Difference.among(0, 5, 8, 9, 12)).isEqualTo(new Difference(8, /* clear= */ false));
  }

  @Test
  void needsAMiddleValue() {
    assertThatIllegalArgumentException().isThrownBy(() -> Difference.among(1, 2));
  }
}
