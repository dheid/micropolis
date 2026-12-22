package micropolisj.presentation.client.keys;

import java.util.EnumSet;
import java.util.Set;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tool.ToolSelection;
import org.jspecify.annotations.Nullable;

/** Remembers the tool the keys take up, in place of the tool palette. */
final class FakeToolSelection implements ToolSelection {

  private @Nullable MicropolisTool tool;
  private final Set<MicropolisTool> removed = EnumSet.noneOf(MicropolisTool.class);

  @Override
  public @Nullable MicropolisTool selected() {
    return tool;
  }

  @Override
  public void select(@Nullable MicropolisTool tool) {
    this.tool = tool;
  }

  @Override
  public boolean offers(MicropolisTool tool) {
    return !removed.contains(tool);
  }

  /** Takes a tool out of the offer, as a rule that is off does. */
  void remove(MicropolisTool tool) {
    removed.add(tool);
  }
}
