package micropolisj.presentation.client.keys;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tool.ToolSelection;
import org.jspecify.annotations.Nullable;

/** Remembers the tool the keys take up, in place of the tool palette. */
final class FakeToolSelection implements ToolSelection {

  private @Nullable MicropolisTool tool;

  @Override
  public @Nullable MicropolisTool selected() {
    return tool;
  }

  @Override
  public void select(@Nullable MicropolisTool tool) {
    this.tool = tool;
  }
}
