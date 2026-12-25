package micropolisj.gameplay.move;

import static com.google.common.base.Preconditions.checkNotNull;

import micropolisj.gameplay.tool.MicropolisTool;

/**
 * One stroke of a tool that was applied, whatever came of it, because even a stroke that fails may
 * draw from chance. These are all that a stroke is made from: begin it at the start, drag it to the
 * end and set it straight or not.
 *
 * @param tool the tool of the stroke
 * @param startX the column where the stroke began
 * @param startY the row where the stroke began
 * @param endX the column it was dragged to, the first one for a single click
 * @param endY the row it was dragged to, the first one for a single click
 * @param straight whether the player asked for a straight line
 */
public record ToolMove(
    MicropolisTool tool, int startX, int startY, int endX, int endY, boolean straight)
    implements PlayerMove {

  /** Refuses a move without its tool. */
  public ToolMove {
    checkNotNull(tool);
  }
}
