package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The model keeps the weak points of the power network while the modern power map is shown. */
class MiniMapModelWeakPointsTest {
  private static final CityLocation MIDDLE = new CityLocation(6, PowerCity.ROW);

  private final DistrictCity city = PowerCity.build();
  private final MiniMapModel model = new MiniMapModel(city.source(), new FakeViewport());

  @BeforeEach
  void modern() {
    model.setMode(GameMode.MODERN);
  }

  private List<CityLocation> marks() {
    return model.getSearches().getWeakPoints().getFound();
  }

  @Test
  void marksTheMiddleOfTheWeakLineAtOnce() {
    model.select(MapState.POWER_OVERLAY);

    assertThat(marks()).containsExactly(MIDDLE);
  }

  @Test
  void marksNothingInTheClassicMode() {
    model.select(MapState.POWER_OVERLAY);

    model.setMode(GameMode.CLASSIC);

    assertThat(marks()).isEmpty();
  }

  @Test
  void marksNothingOnAnotherMap() {
    model.select(MapState.POWER_OVERLAY);

    model.select(MapState.ALL);

    assertThat(marks()).isEmpty();
  }

  @Test
  void keepsNoMarksOfTheDiscardedCity() {
    model.select(MapState.POWER_OVERLAY);

    model.showCity(new DistrictCity().source());

    assertThat(marks()).isEmpty();
  }

  @Test
  void tellsItsListenersWhenTheWeakPointIsGone() {
    AtomicInteger week = new AtomicInteger();
    model.getSearches().setCityTime(week::get);
    model.select(MapState.POWER_OVERLAY);
    AtomicInteger changes = new AtomicInteger();
    model.subscribe(changes::incrementAndGet);
    city.lay(6, PowerCity.ROW, TileConstants.DIRT);
    week.set(4);

    city.report();

    assertThat(changes).hasValue(1);
  }
}
