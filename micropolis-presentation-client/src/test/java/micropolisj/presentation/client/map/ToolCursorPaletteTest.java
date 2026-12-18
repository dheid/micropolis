package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ToolCursorPaletteTest {

  @Test
  void residentialBorderIsItsOwnGreen() {
    assertThat(ToolCursorPalette.forTool(MicropolisTool.RESIDENTIAL).border())
        .isEqualTo(0xff00ff00);
  }

  @Test
  void residentialFillIsTranslucentGreen() {
    assertThat(ToolCursorPalette.forTool(MicropolisTool.RESIDENTIAL).fill()).isEqualTo(0x6000ff00);
  }

  @Test
  void toolWithoutOwnBorderUsesTheSharedBorder() {
    assertThat(ToolCursorPalette.forTool(MicropolisTool.QUERY).border()).isEqualTo(0xffbf7900);
  }

  @Test
  void plainCursorUsesTheSharedFill() {
    assertThat(ToolCursorPalette.plain().fill()).isZero();
  }

  @ParameterizedTest
  @EnumSource(MicropolisTool.class)
  void everyToolHasCursorColors(MicropolisTool tool) {
    assertThat(ToolCursorPalette.forTool(tool)).isNotNull();
  }
}
