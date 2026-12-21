package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;

class MapZoomTest {
  private final MapView view = MapViews.sized(120, 100, 16, 200, 160);
  private final FakePreferenceStore store = new FakePreferenceStore();
  private final UserSettings settings = new UserSettings(store);
  private final MapZoom zoom = new MapZoom(view, settings);

  @Test
  void zoomsOneLevelIn() {
    zoom.step(1);

    assertThat(view.getTileSize()).isEqualTo(24);
  }

  @Test
  void zoomsAroundTheMiddleOfTheView() {
    view.scrollTo(300, 200);

    zoom.step(-1);

    // 12 px tiles: the middle (400, 280) of the view moves to (300, 210)
    assertThat(new int[] {view.getOriginX(), view.getOriginY()}).containsExactly(200, 130);
  }

  @Test
  void zoomsAroundThePointer() {
    view.scrollTo(300, 200);

    zoom.step(1, 50, 60);

    assertThat(new int[] {view.getOriginX(), view.getOriginY()}).containsExactly(475, 330);
  }

  @Test
  void remembersTheZoomOfAStep() {
    zoom.step(1);

    assertThat(new UserSettings(store).getOptions().zoom()).isEqualTo(24);
  }

  @Test
  void zoomsToASizeWithoutRememberingIt() {
    zoom.zoomTo(32);

    assertThat(settings.getOptions().zoom()).isEqualTo(16);
  }

  @Test
  void leavesTheZoomOfAStepToTheMover() {
    RecordingViewMover mover = new RecordingViewMover();
    mover.setTargetTileSize(16);
    new MapZoom(view, settings, mover).step(1, 50, 60);

    assertThat(mover.getCalls()).containsExactly("zoom 24 50 60");
  }

  @Test
  void zoomsFromTheSizeAGlideEndsAt() {
    RecordingViewMover mover = new RecordingViewMover();
    mover.setTargetTileSize(24);
    new MapZoom(view, settings, mover).step(1, 50, 60);

    assertThat(mover.getCalls()).containsExactly("zoom 32 50 60");
  }

  @Test
  void leavesTheZoomToASizeToTheMover() {
    RecordingViewMover mover = new RecordingViewMover();
    new MapZoom(view, settings, mover).zoomTo(32);

    assertThat(mover.getCalls()).containsExactly("zoom 32 100 80");
  }
}
