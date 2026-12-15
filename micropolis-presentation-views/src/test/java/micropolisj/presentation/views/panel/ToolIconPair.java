package micropolisj.presentation.views.panel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import micropolisj.gameplay.tool.MicropolisTool;

/** The original unselected icon of a tool and the generated one without the checkerboard. */
record ToolIconPair(BufferedImage original, BufferedImage flat) {

  static ToolIconPair forTool(MicropolisTool tool) throws IOException {
    return new ToolIconPair(load(tool, "icon"), load(tool, "flat_icon"));
  }

  private static BufferedImage load(MicropolisTool tool, String kind) throws IOException {
    String resource = STRINGS.getString("tool." + tool.name() + "." + kind);
    try (InputStream stream = ToolIconPair.class.getResourceAsStream(resource)) {
      return ImageIO.read(stream);
    }
  }
}
