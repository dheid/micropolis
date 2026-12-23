package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.MapState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Which overlays of the mini map the player shows for the tutorial. */
class TutorialOverlayReportTest {

  @ParameterizedTest
  @CsvSource({
    "CRIME_OVERLAY, SHOWED_CRIME_MAP",
    "FIRE_OVERLAY, SHOWED_FIRE_MAP",
    "POLLUTE_OVERLAY, SHOWED_POLLUTION_MAP",
    "TRAFFIC_OVERLAY, SHOWED_TRAFFIC_MAP"
  })
  void seesAPlayerWhoShowsAnOverlay(MapState overlay, PlayerAction awaited) {
    WatchedWindow window = new WatchedWindow(awaited);

    window.getViews().showMap(overlay);

    assertThat(window.hasSeenIt()).isTrue();
  }

  @Test
  void takesAnotherOverlayForNone() {
    WatchedWindow window = new WatchedWindow(PlayerAction.SHOWED_CRIME_MAP);

    window.getViews().showMap(MapState.POLICE_OVERLAY);

    assertThat(window.hasSeenIt()).isFalse();
  }

  @Test
  void countsAnOverlayThatIsOnScreenAlready() {
    WatchedWindow window = new WatchedWindow(PlayerAction.SHOWED_CRIME_MAP);
    window.getViews().showMap(MapState.CRIME_OVERLAY);

    window.getTown().getTutorial().move(LessonMove.RESTART);

    assertThat(window.hasSeenIt()).isTrue();
  }
}
