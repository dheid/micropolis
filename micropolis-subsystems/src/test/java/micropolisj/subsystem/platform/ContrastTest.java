package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.awt.Color;
import org.junit.jupiter.api.Test;

class ContrastTest {
  @Test
  void blackOnWhiteHasTheHighestRatio() {
    assertThat(Contrast.ratio(Color.BLACK, Color.WHITE)).isCloseTo(21, within(0.01));
  }

  @Test
  void theOrderOfTheColorsDoesNotMatter() {
    assertThat(Contrast.ratio(Color.WHITE, new Color(0x767676))).isCloseTo(4.54, within(0.01));
  }
}
