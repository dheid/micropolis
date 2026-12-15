package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.InputEvent;
import micropolisj.presentation.client.setting.WheelMode;
import org.junit.jupiter.api.Test;

class MapWheelTest {

  private final WheelFixture wheel = new WheelFixture();

  @Test
  void zoomsOutWhenAMouseWheelTurnsDown() {
    wheel.turn(1);

    assertThat(wheel.getZooms()).containsExactly(-1);
  }

  @Test
  void keepsPanningThroughWholeStepsOfATouchpadGesture() {
    wheel.turn(0.5, 0, 1000L);
    wheel.turn(1, 0, 1100L);

    assertThat(wheel.getZooms()).isEmpty();
  }

  @Test
  void zoomsAgainAfterTheTouchpadGestureEnded() {
    wheel.turn(0.5, 0, 1000L);
    wheel.turn(1, 0, 5000L);

    assertThat(wheel.getZooms()).containsExactly(-1);
  }

  @Test
  void zoomsWithControlHeldWhileSetToPan() {
    wheel.setMode(WheelMode.PAN);

    wheel.turn(-1, InputEvent.CTRL_DOWN_MASK, 0L);

    assertThat(wheel.getZooms()).containsExactly(1);
  }

  @Test
  void zoomsOnceForAWholeStepOfSmallMovements() {
    wheel.setMode(WheelMode.ZOOM);

    for (int i = 0; i < 4; i++) {
      wheel.turn(0.25);
    }

    assertThat(wheel.getZooms()).containsExactly(-1);
  }
}
