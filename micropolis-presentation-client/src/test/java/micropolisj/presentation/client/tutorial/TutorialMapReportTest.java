package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.presentation.client.map.AutoFollow;
import micropolisj.presentation.client.maplook.effect.ViewGlider;
import micropolisj.presentation.client.notification.PlaceShower;
import org.junit.jupiter.api.Test;

/** Which changes of the map view are something the player did. */
class TutorialMapReportTest {
  private final WatchedWindow moving = new WatchedWindow(PlayerAction.MOVED_MAP);

  @Test
  void seesAPlayerWhoDragsTheMap() {
    moving.getView().scrollBy(40, 0);

    assertThat(moving.hasSeenIt()).isTrue();
  }

  @Test
  void seesAPlayerWhoClicksOnTheSmallMap() {
    moving.getViews().getMiniMap().centerOn(10, 10);

    assertThat(moving.hasSeenIt()).isTrue();
  }

  @Test
  void seesAPlayerWhoZooms() {
    WatchedWindow zooming = new WatchedWindow(PlayerAction.ZOOMED_MAP);

    zooming.getView().zoomTo(32, 400, 300);

    assertThat(zooming.hasSeenIt()).isTrue();
  }

  @Test
  void takesAZoomForNoMove() {
    moving.getView().zoomTo(32, 400, 300);

    assertThat(moving.hasSeenIt()).isFalse();
  }

  @Test
  void takesAGlidingZoomForNoMove() {
    ViewGlider glider = new ViewGlider(moving.getView());
    glider.setGliding(true);

    glider.zoomTo(32, 100, 100);
    for (long millis = 0; millis <= 1000; millis += 20) {
      glider.frame(millis);
    }

    assertThat(moving.hasSeenIt()).isFalse();
  }

  @Test
  void takesAResizedWindowForNoMove() {
    moving.getView().resize(1600, 1200);

    assertThat(moving.hasSeenIt()).isFalse();
  }

  @Test
  void takesTheWayToAnEventForNoMove() {
    new AutoFollow(() -> true, () -> false, moving.getView()).follow(new CityLocation(5, 5));

    assertThat(moving.hasSeenIt()).isFalse();
  }

  @Test
  void takesShowOnMapForNoMove() {
    new PlaceShower(moving.getViews().getMiniMap()).show(null, new CityLocation(5, 5));

    assertThat(moving.hasSeenIt()).isFalse();
  }

  @Test
  void takesTheViewOfAnotherCityForNoMove() {
    moving.getView().scrollTo(0, 0);
    WatchedWindow window = new WatchedWindow(PlayerAction.MOVED_MAP);

    window.getViews().getMiniMap().showCity(new LessonTown().getCity().getMapSource());
    window.getViews().getMiniMap().showCity(window.getTown().getCity().getMapSource());

    assertThat(window.hasSeenIt()).isFalse();
  }
}
