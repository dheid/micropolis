package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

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
    wheel.turnAt(0.5, 1000L);
    wheel.turnAt(1, 1100L);

    assertThat(wheel.getZooms()).isEmpty();
  }

  @Test
  void zoomsAgainAfterTheTouchpadGestureEnded() {
    wheel.turnAt(0.5, 1000L);
    wheel.turnAt(1, 5000L);

    assertThat(wheel.getZooms()).containsExactly(-1);
  }

  @Test
  void zoomsWithControlHeldWhileSetToPan() {
    wheel.setMode(WheelMode.PAN);

    wheel.turnWithControl(-1);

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
