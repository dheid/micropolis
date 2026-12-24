package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.MapState;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The classic mode has no map of change, and the model says when the year start is known. */
class MiniMapModelModeTest {
  private static final int YEAR = 48;

  private final YearStartCity city = new YearStartCity();
  private final MiniMapModel model = new MiniMapModel(city.source(), new FakeViewport());

  @Test
  void keepsTheMapOfChangeInTheModernMode() {
    model.setMode(GameMode.MODERN);

    model.select(MapState.LANDVALUE_CHANGE_OVERLAY);

    assertThat(model.getState()).isEqualTo(MapState.LANDVALUE_CHANGE_OVERLAY);
  }

  @Test
  void showsTheLandValueInsteadWhenTheModeTurnsClassic() {
    model.setMode(GameMode.MODERN);
    model.select(MapState.LANDVALUE_CHANGE_OVERLAY);

    model.setMode(GameMode.CLASSIC);

    assertThat(model.getState()).isEqualTo(MapState.LANDVALUE_OVERLAY);
  }

  @Test
  void showsTheLandValueWhenTheMapOfChangeIsChosenInTheClassicMode() {
    model.setMode(GameMode.CLASSIC);

    model.select(MapState.LANDVALUE_CHANGE_OVERLAY);

    assertThat(model.getState()).isEqualTo(MapState.LANDVALUE_OVERLAY);
  }

  @Test
  void showsThePlainMapWhenTheDistrictsAreChosenInTheClassicMode() {
    model.setMode(GameMode.CLASSIC);

    model.select(MapState.DISTRICT_OVERLAY);

    assertThat(model.getState()).isEqualTo(MapState.ALL);
  }

  @Test
  void tellsItsListenersWhenTheStartOfTheYearIsKnown() {
    city.follow(model.getYearStart());
    List<Boolean> known = new ArrayList<>();
    model.subscribe(() -> known.add(model.getYearStart().isKnown()));

    city.evaluateAt(YEAR);

    assertThat(known).containsExactly(true);
  }
}
