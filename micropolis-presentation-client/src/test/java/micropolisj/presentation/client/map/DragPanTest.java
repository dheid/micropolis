package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DragPanTest {
  private static final boolean SPACE_UP = false;
  private static final boolean SPACE_HELD = true;
  private final MapView view = MapViews.sized(120, 100, 16, 200, 200);

  private int[] dragWith(boolean spaceHeld, PointerButton button) {
    DragPan pan = new DragPan(view, () -> spaceHeld);
    pan.press(button, 100, 100);
    pan.drag(70, 80);
    pan.release(button);
    return new int[] {view.getOriginX(), view.getOriginY()};
  }

  @Test
  void draggingWithTheMiddleButtonScrollsTheMap() {
    assertThat(dragWith(SPACE_UP, PointerButton.MIDDLE)).containsExactly(30, 20);
  }

  @Test
  void draggingWithThePrimaryButtonWhileSpaceIsHeldScrollsTheMap() {
    assertThat(dragWith(SPACE_HELD, PointerButton.PRIMARY)).containsExactly(30, 20);
  }

  @Test
  void draggingWithThePrimaryButtonKeepsTheMapInPlace() {
    assertThat(dragWith(SPACE_UP, PointerButton.PRIMARY)).containsExactly(0, 0);
  }

  @Test
  void releasingAnotherButtonLeavesThePanningGoing() {
    DragPan pan = new DragPan(view, () -> false);
    pan.press(PointerButton.MIDDLE, 100, 100);

    pan.release(PointerButton.PRIMARY);

    assertThat(pan.isPanning()).isTrue();
  }

  @Test
  void releasingTheDraggingButtonEndsThePanning() {
    DragPan pan = new DragPan(view, () -> false);
    pan.press(PointerButton.MIDDLE, 100, 100);

    pan.release(PointerButton.MIDDLE);

    assertThat(pan.isPanning()).isFalse();
  }
}
