package micropolisj.presentation.client.pie;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * Where the pointer points to on a posted menu. A stroke of the button that posted it counts from
 * where it was pressed, also near the edge of the map, where the menu is moved inwards.
 */
@RequiredArgsConstructor
final class PieStroke {
  // the pointer must leave the middle of the menu this far, in dp, to point at an entry
  private static final int DEAD_RADIUS = 12;

  private final PiePopup popup;

  // the button that posted the menu is still held
  @Getter(AccessLevel.PACKAGE)
  @Setter
  private boolean stroking;

  private int originX;
  private int originY;

  void post(PieKind kind, int x, int y) {
    originX = x;
    originY = y;
    popup.post(kind, x, y);
  }

  /** The slot the pointer at ({@code x}, {@code y}) points at, -1 for none. */
  int slotAt(int x, int y) {
    Optional<PieView> open = popup.view();
    if (open.isEmpty()) {
      return -1;
    }
    boolean fromOrigin = stroking || !open.get().visible();
    double dx = x - (fromOrigin ? originX : open.get().x());
    double dy = y - (fromOrigin ? originY : open.get().y());
    if (Math.hypot(dx, dy) < DEAD_RADIUS * popup.getScale()) {
      return -1;
    }
    return PieLayout.slotAt(open.get().kind(), open.get().slots(), dx, dy);
  }
}
