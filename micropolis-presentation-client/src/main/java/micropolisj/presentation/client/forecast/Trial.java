package micropolisj.presentation.client.forecast;

import micropolisj.gameplay.tool.ToolResult;

/**
 * What one pair of copies found.
 *
 * @param result what came of the tool
 * @param change how the copy with the tool differs from the one without
 */
record Trial(ToolResult result, Reading change) {

  /** Stands for a pair that nobody waits for any more. */
  static final Trial ABANDONED = new Trial(ToolResult.NONE, Reading.NOTHING);
}
