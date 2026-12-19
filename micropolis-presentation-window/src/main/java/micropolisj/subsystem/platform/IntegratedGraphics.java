package micropolisj.subsystem.platform;

import java.util.List;
import java.util.Properties;

/**
 * Which GPU draws the game on a notebook with two of them: the integrated one, because waking the
 * discrete GPU for a 2D tile map costs battery (docs/SUSTAINABILITY.md).
 */
public final class IntegratedGraphics {

  /** Skiko reads this name for Metal and Direct3D, before the two names of one API. */
  private static final String PRIORITY = "skiko.gpu.priority";

  private static final List<String> PRIORITY_NAMES =
      List.of(PRIORITY, "skiko.metal.gpu.priority", "skiko.directx.gpu.priority");

  private IntegratedGraphics() {}

  /**
   * Asks Skiko for the integrated GPU, unless the player chose a GPU with one of its properties.
   * Skiko reads them once, so call this before the first Compose window opens.
   */
  public static void prefer(Properties properties) {
    if (PRIORITY_NAMES.stream().noneMatch(properties::containsKey)) {
      properties.setProperty(PRIORITY, "integrated");
    }
  }
}
