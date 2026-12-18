package micropolisj.presentation.client.map;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.setting.WheelMode;

/** A wheel over a map of 2000 by 2000 pixels, larger than the view, scrolled to its middle. */
final class WheelFixture {
  private final MapView view = MapViews.sized(125, 125, 16, 200, 200);
  @Getter private final List<Integer> zooms = new ArrayList<>();
  @Setter private WheelMode mode = WheelMode.AUTOMATIC;
  private final MapWheel wheel =
      new MapWheel(() -> mode, (direction, x, y) -> zooms.add(direction), view);

  WheelFixture() {
    view.scrollTo(500, 500);
  }

  int[] position() {
    return new int[] {view.getOriginX(), view.getOriginY()};
  }

  void turn(double rotation) {
    turnAt(rotation, 0L);
  }

  void turnAt(double rotation, long when) {
    wheel.turn(new WheelTurn(rotation, /* shift= */ false, /* control= */ false, when, 1, 1));
  }

  void turnSideways(double rotation) {
    wheel.turn(new WheelTurn(rotation, /* shift= */ true, /* control= */ false, 0L, 1, 1));
  }

  void turnWithControl(double rotation) {
    wheel.turn(new WheelTurn(rotation, /* shift= */ false, /* control= */ true, 0L, 1, 1));
  }
}
