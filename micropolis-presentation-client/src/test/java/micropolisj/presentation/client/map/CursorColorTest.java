package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CursorColorTest {

  @Test
  void parsesHexColors() {
    assertThat(CursorColor.parse("#bf7900")).isEqualTo(0xffbf7900);
  }

  @Test
  void parsesRgbaColorsWithFractionalAlpha() {
    assertThat(CursorColor.parse("rgba(93,94,95,0.375)")).isEqualTo(0x605d5e5f);
  }

  @Test
  void capsFullAlpha() {
    assertThat(CursorColor.parse("rgba(1,2,3,1.0)") >>> 24).isEqualTo(255);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "#fff", "0xbf7900", "red", "rgba(1,2,3,0.5", "#gggggg", "rgba(1,2)"})
  void rejectsOtherFormats(String text) {
    assertThatThrownBy(() -> CursorColor.parse(text)).isInstanceOf(RuntimeException.class);
  }
}
