package micropolisj.subsystem.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ColorParserTest {

  @Test
  void parsesHexColors() {
    assertThat(ColorParser.parseColor("#bf7900")).isEqualTo(new Color(0xbf, 0x79, 0x00));
  }

  @Test
  void parsesRgbaColorsWithFractionalAlpha() {
    assertThat(ColorParser.parseColor("rgba(93,94,95,0.375)")).isEqualTo(new Color(93, 94, 95, 96));
  }

  @Test
  void capsFullAlpha() {
    assertThat(ColorParser.parseColor("rgba(1,2,3,1.0)").getAlpha()).isEqualTo(255);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "#fff", "0xbf7900", "red", "rgba(1,2,3,0.5", "#gggggg"})
  void rejectsOtherFormats(String text) {
    assertThatThrownBy(() -> ColorParser.parseColor(text)).isInstanceOf(RuntimeException.class);
  }
}
