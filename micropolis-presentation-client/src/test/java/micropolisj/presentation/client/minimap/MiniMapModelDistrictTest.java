package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The model keeps the districts of the city it shows. */
class MiniMapModelDistrictTest {
  private final DistrictCity city = new DistrictCity();
  private final MiniMapModel model = new MiniMapModel(city.source(), new FakeViewport());
  private final AtomicInteger week = new AtomicInteger();

  @BeforeEach
  void choose() {
    model.getSearches().setCityTime(week::get);
    model.setMode(GameMode.MODERN);
    model.select(MapState.DISTRICT_OVERLAY);
  }

  @Test
  void tellsItsListenersWhenTheDistrictsChanged() {
    AtomicInteger changes = new AtomicInteger();
    model.subscribe(changes::incrementAndGet);
    city.lay(3, 3, TileConstants.LVRAIL);
    week.set(4);

    city.report();

    assertThat(changes).hasValue(1);
  }

  @Test
  void showsTheDistrictsOfAnotherCity() {
    DistrictCity other = new DistrictCity();
    other.lay(3, 3, TileConstants.LVRAIL);

    model.showCity(other.source());

    assertThat(model.getSearches().getDistricts().getFound())
        .hasSize(DistrictCity.HEIGHT * (DistrictCity.WIDTH - 1) - 1);
  }
}
