package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.game.PlayerView;
import micropolisj.presentation.client.game.PlayerViewState;
import org.junit.jupiter.api.Test;

class PlayerViewReportTest {
  private final MapView view = MapViews.sized(120, 100, 16, 160, 160);
  private final PlayerViewState state = new PlayerViewState();

  @Test
  void reportsTheTileInTheMiddleOfTheVisibleArea() {
    PlayerViewReport.start(view, state);

    view.scrollTo(160, 320);

    PlayerView shown = state.getView();
    assertThat(new int[] {shown.centerX(), shown.centerY()}).containsExactly(15, 25);
  }

  @Test
  void reportsTheZoomLevel() {
    PlayerViewReport.start(view, state);

    view.zoomTo(24, 0, 0);

    assertThat(state.getView().tileSize()).isEqualTo(24);
  }
}
