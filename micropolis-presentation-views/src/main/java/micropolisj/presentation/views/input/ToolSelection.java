package micropolisj.presentation.views.input;

import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/** The tool the player builds with, or none before the first choice. */
public interface ToolSelection {
  /** The tool in use. */
  @Nullable MicropolisTool selected();

  /** Takes up {@code tool}, or puts the tool down. */
  void select(@Nullable MicropolisTool tool);
}
