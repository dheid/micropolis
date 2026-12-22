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

  /** The boxes of the entries {@code slots} of the menu {@code kind}. */
  public static List<PieBox> boxes(PieKind kind, List<PieSlot> slots) {
    int radius = kind.radius();
    List<PieBox> boxes = ring(kind, slots, radius);
    // entries beyond those of the original widen the ring just enough that none covers another
    while (slots.size() > kind.slots().size() && anyOverlap(boxes)) {
      radius++;
      boxes = ring(kind, slots, radius);
    }
    return boxes;
  }

  private static List<PieBox> ring(PieKind kind, List<PieSlot> slots, int radius) {
    List<PieBox> boxes = new ArrayList<>();
    for (int index = 0; index < slots.size(); index++) {
      boxes.add(box(kind, slots, index, radius));
    }
    return List.copyOf(boxes);
  }

  private static boolean anyOverlap(List<PieBox> boxes) {
    for (int first = 0; first < boxes.size(); first++) {
      for (int second = first + 1; second < boxes.size(); second++) {
        if (boxes.get(first).overlaps(boxes.get(second))) {
          return true;
        }
      }
    }
    return false;
  }

  /** The part of the screen that {@code kind} and its name plate cover. */
  public static PieExtent extent(PieKind kind, List<PieSlot> slots) {
    int left = PLATE_HALF_WIDTH;
    int top = 0;
    int right = PLATE_HALF_WIDTH;
    int bottom = 0;
    for (PieBox box : boxes(kind, slots)) {
      left = Math.max(left, -box.x());
      top = Math.max(top, -box.y());
      right = Math.max(right, box.x() + box.width());
      bottom = Math.max(bottom, box.y() + box.height());
    }
    return new PieExtent(left, top + PLATE_ROOM, right, bottom);
  }

  /** The slot in the direction of ({@code dx}, {@code dy}), {@code dy} pointing down. */
  public static int slotAt(PieKind kind, List<PieSlot> slots, double dx, double dy) {
    int count = slots.size();
    double degrees = Math.toDegrees(Math.atan2(-dy, dx)) - kind.startAngle();
    return Math.floorMod((int) Math.round(degrees * count / 360), count);
  }

  private static PieBox box(PieKind kind, List<PieSlot> slots, int index, int radius) {
    PieSlot slot = slots.get(index);
    double angle = Math.toRadians(kind.startAngle() + 360.0 * index / slots.size());
    int x = (int) (radius * Math.cos(angle) + slot.shiftX());
    int up = (int) (radius * Math.sin(angle) + slot.shiftY());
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
