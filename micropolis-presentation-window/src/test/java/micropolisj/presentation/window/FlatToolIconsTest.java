package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.EnumSource.Mode.EXCLUDE;

import java.awt.Dimension;
import java.io.IOException;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * The generated unselected tool icons ({@code tools/flatten_tool_icons.py}) show their picture on
 * one flat color instead of a black-and-white checkerboard.
 */
class FlatToolIconsTest {

  @ParameterizedTest
  @EnumSource(MicropolisTool.class)
  void keepsTheSizeOfTheOriginal(MicropolisTool tool) throws IOException {
    ToolIconPair pair = ToolIconPair.forTool(tool);

    assertThat(new Dimension(pair.flat().getWidth(), pair.flat().getHeight()))
        .isEqualTo(new Dimension(pair.original().getWidth(), pair.original().getHeight()));
  }

  @ParameterizedTest
  @EnumSource(MicropolisTool.class)
  void leavesNoBlackAndWhitePatternBehind(MicropolisTool tool) throws IOException {
    assertThat(IconPixels.alternatingSquares(ToolIconPair.forTool(tool).flat())).isZero();
  }

  @ParameterizedTest
  @EnumSource(MicropolisTool.class)
  void changesOnlyBlackAndWhitePixelsToTheFlatColor(MicropolisTool tool) throws IOException {
    assertThat(IconPixels.wronglyChanged(ToolIconPair.forTool(tool))).isZero();
  }

  // not for the chalk and the eraser: their art of the original is light gray itself, so that its
  // outlines have no more contrast on the flat gray than on the checkerboard
  @ParameterizedTest
  @EnumSource(
      value = MicropolisTool.class,
      mode = EXCLUDE,
      names = {"CHALK", "ERASER"})
  void makesMoreOutlinePixelsStandOutFromTheBackground(MicropolisTool tool) throws IOException {
    ToolIconPair pair = ToolIconPair.forTool(tool);

    assertThat(IconPixels.outlineContrastOnFlat(pair))
        .isGreaterThan(IconPixels.outlineContrastOnCheckerboard(pair));
  }
}
