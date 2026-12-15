package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ToolCursorPaletteTest {

  @Test
  void residentialBorderIsItsOwnGreen() {
    assertThat(ToolCursorPalette.forTool(MicropolisTool.RESIDENTIAL).border())
        .isEqualTo(new Color(0, 255, 0));
  }

  @Test
  void residentialFillIsTranslucentGreen() {
    assertThat(ToolCursorPalette.forTool(MicropolisTool.RESIDENTIAL).fill())
        .isEqualTo(new Color(0, 255, 0, 96));
  }

  @Test
  void toolWithoutOwnBorderUsesTheSharedBorder() {
    assertThat(ToolCursorPalette.forTool(MicropolisTool.QUERY).border())
        .isEqualTo(new Color(0xbf, 0x79, 0x00));
  }

  @Test
  void plainCursorUsesTheSharedFill() {
    assertThat(ToolCursorPalette.plain().fill()).isEqualTo(new Color(0, 0, 0, 0));
  }

  @ParameterizedTest
  @EnumSource(MicropolisTool.class)
  void everyToolHasCursorColors(MicropolisTool tool) {
    assertThat(ToolCursorPalette.forTool(tool)).isNotNull();
  }
}
