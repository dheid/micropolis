package micropolisj.gameplay.tool;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Delegate;

/** A tool target that counts how often the city is told that the grid changed. */
@RequiredArgsConstructor
final class GridChangeCounter implements ToolTarget {
  @Delegate private final ToolTarget target;
  @Getter private int notifications;

  @Override
  public void gridChanged() {
    notifications++;
    target.gridChanged();
  }
}
