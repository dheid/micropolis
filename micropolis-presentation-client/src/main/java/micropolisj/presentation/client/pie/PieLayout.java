package micropolisj.presentation.client.pie;

import java.util.ArrayList;
import java.util.List;

/** The geometry of the pie menus, taken from {@code LayoutPieMenu} in {@code w_piem.c}. */
public final class PieLayout {
  /** The room the name plate takes above the entries, in dp. */
  public static final int PLATE_ROOM = 44;

  private static final int PLATE_HALF_WIDTH = 110;
  private static final int STRAIGHT = 2;

  private PieLayout() {}

  /** The boxes of the entries of {@code kind}; empty slots have none. */
  public static List<PieBox> boxes(PieKind kind) {
    List<PieBox> boxes = new ArrayList<>();
    for (int index = 0; index < kind.slots().size(); index++) {
      PieSlot slot = kind.slots().get(index);
      if (!slot.isEmpty()) {
        boxes.add(box(kind, slot, index));
      }
    }
    return List.copyOf(boxes);
  }

  /** The part of the screen that {@code kind} and its name plate cover. */
  public static PieExtent extent(PieKind kind) {
    int left = PLATE_HALF_WIDTH;
    int top = 0;
    int right = PLATE_HALF_WIDTH;
    int bottom = 0;
    for (PieBox box : boxes(kind)) {
      left = Math.max(left, -box.x());
      top = Math.max(top, -box.y());
      right = Math.max(right, box.x() + box.width());
      bottom = Math.max(bottom, box.y() + box.height());
    }
    return new PieExtent(left, top + PLATE_ROOM, right, bottom);
  }

  /**
   * The slot in the direction of ({@code dx}, {@code dy}), {@code dy} pointing down, or -1 if that
   * slot is empty.
   */
  public static int slotAt(PieKind kind, double dx, double dy) {
    int count = kind.slots().size();
    double degrees = Math.toDegrees(Math.atan2(-dy, dx)) - kind.startAngle();
    int index = Math.floorMod((int) Math.round(degrees * count / 360), count);
    return kind.slots().get(index).isEmpty() ? -1 : index;
  }

  private static PieBox box(PieKind kind, PieSlot slot, int index) {
    double angle = Math.toRadians(kind.startAngle() + 360.0 * index / kind.slots().size());
    int x = (int) (kind.radius() * Math.cos(angle) + slot.shiftX());
    int up = (int) (kind.radius() * Math.sin(angle) + slot.shiftY());
    if (Math.abs(x) <= STRAIGHT) {
      // above and below the middle the box is centered and lies wholly on its side
      x -= slot.width() / 2;
      up -= up < 0 ? slot.height() : 0;
    } else {
      x -= x < 0 ? slot.width() : 0;
      up -= slot.height() / 2;
    }
    return new PieBox(index, x, -up - slot.height(), slot.width(), slot.height());
  }
}
