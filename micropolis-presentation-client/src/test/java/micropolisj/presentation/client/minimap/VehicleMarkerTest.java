package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class VehicleMarkerTest {
  private static SpriteView sprite(SpriteKind kind, int frame) {
    return new PlacedSprite(kind, 160, 320, frame);
  }

  @Test
  void marksTheMiddleOfTheImageInPixelsOfTheSmallMap() {
    assertThat(VehicleMarker.shownOf(sprite(SpriteKind.SHI, 1)))
        .containsExactly(new VehicleMarker(SpriteKind.SHI, 30, 60));
  }

  @Test
  void leavesOutASpriteThatIsGone() {
    assertThat(VehicleMarker.shownOf(sprite(SpriteKind.AIR, 0))).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(names = {"EXP", "BUS"})
  void leavesOutExplosionsAndBuses(SpriteKind kind) {
    assertThat(VehicleMarker.shownOf(sprite(kind, 1))).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(names = {"TRA", "COP", "AIR", "SHI", "GOD", "TOR"})
  void marksVehiclesAndMovingDisasters(SpriteKind kind) {
    assertThat(VehicleMarker.shownOf(sprite(kind, 1))).hasSize(1);
  }
}
