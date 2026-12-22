package micropolisj.presentation.client.pie;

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
          int next = open.active();
          if (next < 0) {
            next = PieLayout.slotAt(open.kind(), open.slots(), 0, UP);
          } else {
            next = Math.floorMod(next + step, open.slots().size());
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
