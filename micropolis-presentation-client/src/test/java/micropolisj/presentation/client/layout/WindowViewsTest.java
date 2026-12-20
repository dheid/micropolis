package micropolisj.presentation.client.layout;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.minimap.FakeViewport;
import org.junit.jupiter.api.Test;

class WindowViewsTest {
  private final WindowViews views =
      new WindowViews(new City(new Random(1)).getMapSource(), new FakeViewport());

  @Test
  void unfoldsTheSidePanelForAChosenMap() {
    views.getSide().toggle();

    views.showMap(MapState.CRIME_OVERLAY);

    assertThat(views.getSide().isFolded()).isFalse();
  }

  @Test
  void unfoldsTheMiniMapForAChosenMap() {
    views.getSidePanel().toggleMiniMap();

    views.showMap(MapState.CRIME_OVERLAY);

    assertThat(views.getSidePanel().view().miniMapFolded()).isFalse();
  }

  @Test
  void showsAnEvaluationThatTheFoldedPanelHid() {
    views.getSide().toggle();

    views.toggleEvaluation();

    assertThat(views.shown().evaluation()).isTrue();
  }
}
