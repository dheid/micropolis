package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class AutoFollowTest {
  private final MapView view = MapViews.sized(120, 100, 16, 160, 160);
  private boolean autoGo = true;
  private boolean drawing;
  private final AutoFollow autoFollow = new AutoFollow(() -> autoGo, () -> drawing, view);

  private int[] follow(@Nullable CityLocation location) {
    autoFollow.follow(location);
    return new int[] {view.getOriginX(), view.getOriginY()};
  }

  @Test
  void centersOnTheLocationOfAMessage() {
    assertThat(follow(new CityLocation(60, 50))).containsExactly(888, 728);
  }

  @Test
  void stopsAtTheEdgeOfTheMap() {
    assertThat(follow(new CityLocation(0, 99))).containsExactly(0, 100 * 16 - 160);
  }

  @Test
  void staysWhenSwitchedOff() {
    autoGo = false;

    assertThat(follow(new CityLocation(60, 50))).containsExactly(0, 0);
  }

  @Test
  void staysWhileAStrokeIsDrawn() {
    drawing = true;

    assertThat(follow(new CityLocation(60, 50))).containsExactly(0, 0);
  }

  @Test
  void staysForAMessageWithoutLocation() {
    assertThat(follow(null)).containsExactly(0, 0);
  }
}
