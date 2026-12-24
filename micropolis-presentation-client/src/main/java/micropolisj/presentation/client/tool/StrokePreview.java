package micropolisj.presentation.client.tool;

import micropolisj.gameplay.tool.ToolStroke;

/** What may show the effect of a finished stroke instead of letting it build. */
@FunctionalInterface
public interface StrokePreview {

  /**
   * Offers a stroke that the player has finished.
   *
   * @return whether it is previewed, so that it must not be applied
   */
  boolean takes(ToolStroke stroke);

  /** The player took up another tool. */
  default void toolChanged() {
    // most previews do not depend on the tool in hand
  }
}
