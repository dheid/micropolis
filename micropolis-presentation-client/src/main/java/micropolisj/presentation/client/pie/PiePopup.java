package micropolisj.presentation.client.pie;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/**
 * Which pie menu is posted and where. As in the original it is drawn only after a moment, so that a
 * quick stroke chooses a tool without a menu flashing up.
 */
@RequiredArgsConstructor
final class PiePopup {
  static final int DELAY_MILLIS = 250;

  private final PieArea map;
  private final Scheduler scheduler;
  private final Predicate<MicropolisTool> offers;
  private final List<Runnable> subscribers = new CopyOnWriteArrayList<>();
  private @Nullable ScheduledTask delay;
  private @Nullable PieView posted;

  // pixels of the map per dp of the menu
  @Getter private double scale = 1;

  Optional<PieView> view() {
    return Optional.ofNullable(posted);
  }

  void scaleTo(double newScale) {
    checkArgument(newScale > 0, "Scale %s", newScale);
    scale = newScale;
  }

  /** Posts {@code kind} around ({@code x}, {@code y}), moved inwards so that it fits the map. */
  void post(PieKind kind, int x, int y) {
    List<PieSlot> slots = kind.slots(offers);
    PieExtent extent = PieLayout.extent(kind, slots);
    int left = (int) Math.ceil(extent.left() * scale);
    int top = (int) Math.ceil(extent.top() * scale);
    int right = map.getWidth() - (int) Math.ceil(extent.right() * scale);
    int bottom = map.getHeight() - (int) Math.ceil(extent.bottom() * scale);
    int middleX = Math.max(left, Math.min(right, x));
    int middleY = Math.max(top, Math.min(bottom, y));
    change(new PieView(kind, slots, middleX, middleY, -1, /* visible= */ false));
    restartDelay();
  }

  /** The pointer moved, so a menu not drawn yet waits again. */
  void restartDelay() {
    if (posted == null || posted.visible()) {
      return;
    }
    stopDelay();
    delay = scheduler.repeat(DELAY_MILLIS, this::reveal);
  }

  void reveal() {
    stopDelay();
    if (posted != null) {
      change(
          new PieView(
              posted.kind(),
              posted.slots(),
              posted.x(),
              posted.y(),
              posted.active(),
              /* visible= */ true));
    }
  }

  void highlight(int slot) {
    if (posted != null && posted.active() != slot) {
      change(
          new PieView(
              posted.kind(), posted.slots(), posted.x(), posted.y(), slot, posted.visible()));
    }
  }

  void close() {
    stopDelay();
    change(null);
  }

  Runnable subscribe(Runnable subscriber) {
    subscribers.add(subscriber);
    return () -> subscribers.remove(subscriber);
  }

  private void change(@Nullable PieView next) {
    posted = next;
    subscribers.forEach(Runnable::run);
  }

  private void stopDelay() {
    if (delay != null) {
      delay.cancel();
      delay = null;
    }
  }
}
