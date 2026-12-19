package micropolisj.presentation.client.pie;

import java.util.List;
import lombok.RequiredArgsConstructor;

/** The pie menu by keyboard: posted in the middle of the map, then walked and chosen by keys. */
@RequiredArgsConstructor
public final class PieKeys {
  private static final double UP = -1;

  private final PieMenu menu;

  /** Posts the first menu around ({@code x}, {@code y}), shown at once. */
  public void open(int x, int y) {
    menu.cancel();
    menu.press(x, y);
    // as if the button were released in the middle: the menu stays and shows
    menu.release(x, y);
  }

  /** Highlights the entry {@code step} places further counterclockwise, at first the upper one. */
  public void turn(int step) {
    menu.view()
        .ifPresent(open -> {
          List<PieSlot> slots = open.kind().slots();
          int next = open.active();
          if (next < 0) {
            next = PieLayout.slotAt(open.kind(), 0, UP);
          } else {
            do {
              next = Math.floorMod(next + step, slots.size());
            } while (slots.get(next).isEmpty());
          }
          menu.highlight(next);
        });
  }

  /** Takes the highlighted entry. */
  public void take() {
    menu.view()
        .filter(open -> open.active() >= 0)
        .ifPresent(open -> menu.choose(open.active(), open.x(), open.y()));
  }
}
