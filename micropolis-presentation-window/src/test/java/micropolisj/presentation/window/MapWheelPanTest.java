package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Point;
import java.awt.event.InputEvent;
import micropolisj.presentation.client.setting.WheelMode;
import org.junit.jupiter.api.Test;

class MapWheelPanTest {

  private final WheelFixture wheel = new WheelFixture();

  @Test
  void pansVerticallyWithAPreciseTouchpad() {
    wheel.turn(0.5);

    assertThat(wheel.position()).isEqualTo(new Point(500, 524));
  }

  @Test
  void pansHorizontallyWhenTheGestureIsSideways() {
    wheel.turn(-1, InputEvent.SHIFT_DOWN_MASK, 0L);

    assertThat(wheel.position()).isEqualTo(new Point(452, 500));
  }

  @Test
  void addsUpTinyMovements() {
    for (int i = 0; i < 10; i++) {
      wheel.turn(0.01);
    }

    assertThat(wheel.position()).isEqualTo(new Point(500, 505));
  }

  @Test
  void stopsAtTheEdgeOfTheMap() {
    wheel.turn(-100.5);

    assertThat(wheel.position()).isEqualTo(new Point(500, 0));
  }

  @Test
  void pansWithAMouseWheelWhenSetToPan() {
    wheel.setMode(WheelMode.PAN);

    wheel.turn(1);

    assertThat(wheel.position()).isEqualTo(new Point(500, 548));
  }
}
