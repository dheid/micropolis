package micropolisj.presentation.client.keys;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MapDragKeyTest {

  private static MapDragKey pressedOverTheMap() {
    MapDragKey space = new MapDragKey(() -> true);
    space.pressed();
    return space;
  }

  @Test
  void isHeldOnceSpaceIsPressedOverTheMap() {
    assertThat(pressedOverTheMap().isHeld()).isTrue();
  }

  @Test
  void takesSpaceAwayFromTheFocusedControlOverTheMap() {
    assertThat(new MapDragKey(() -> true).pressed()).isTrue();
  }

  @Test
  void leavesSpaceToTheFocusedControlElsewhere() {
    assertThat(new MapDragKey(() -> false).pressed()).isFalse();
  }

  @Test
  void takesTheTypedSpaceWhileHeld() {
    assertThat(pressedOverTheMap().typed(' ')).isTrue();
  }

  @Test
  void leavesOtherTypedCharactersAlone() {
    assertThat(pressedOverTheMap().typed('p')).isFalse();
  }

  @Test
  void isNoLongerHeldOnceSpaceIsReleased() {
    MapDragKey space = pressedOverTheMap();

    space.released();

    assertThat(space.isHeld()).isFalse();
  }

  @Test
  void ignoresTheReleaseOfASpaceThatWasNotHeld() {
    assertThat(new MapDragKey(() -> true).released()).isFalse();
  }

  @Test
  void isForgottenOnReset() {
    MapDragKey space = pressedOverTheMap();

    space.reset();

    assertThat(space.isHeld()).isFalse();
  }
}
