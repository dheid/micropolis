package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** When the districts of the small map are computed. */
class ShownDistrictsTest {
  private static final int MONTH = 4;

  private final DistrictCity city = new DistrictCity();
  private final ShownDistricts districts = new ShownDistricts();
  private final AtomicInteger week = new AtomicInteger();
  private final AtomicInteger redraws = new AtomicInteger();
  private List<MiniMapShade> first = List.of();

  @BeforeEach
  void choose() {
    districts.setCityTime(week::get);
    districts.setListener(redraws::incrementAndGet);
    districts.show(city.source(), MapState.DISTRICT_OVERLAY);
    first = districts.getShades();
  }

  private void buildRail() {
    city.lay(3, 3, TileConstants.LVRAIL);
  }

  @Test
  void computesThemWhenTheMapIsChosen() {
    assertThat(first).isNotEmpty();
  }

  @Test
  void keepsNoneWhileAnotherMapIsShown() {
    districts.show(city.source(), MapState.ALL);

    assertThat(districts.getShades()).isEmpty();
  }

  @Test
  void waitsForTheNextMonth() {
    buildRail();

    city.report();

    assertThat(districts.getShades()).isNotEmpty().isSameAs(first);
  }

  @Test
  void computesThemAgainOnceTheMonthPassed() {
    buildRail();
    week.set(MONTH);

    city.report();

    assertThat(districts.getShades()).isNotEqualTo(first);
  }

  @Test
  void asksForARedrawWhenTheyChanged() {
    buildRail();
    week.set(MONTH);

    city.report();

    assertThat(redraws).hasValue(1);
  }

  @Test
  void computesNothingWhileThePausedGameReportsNothing() {
    week.set(MONTH);

    buildRail();

    assertThat(districts.getShades()).isNotEmpty().isSameAs(first);
  }

  @Test
  void asksForNoRedrawWhenNoTileChanged() {
    week.set(MONTH);

    city.report();

    assertThat(List.of(redraws.get(), districts.getShades().size()))
        .containsExactly(0, DistrictCity.HEIGHT * (DistrictCity.WIDTH - 1));
  }

  @Test
  void computesThemAtOnceWhenTheMapIsReplaced() {
    buildRail();

    city.replaceMap();

    assertThat(districts.getShades()).isNotEqualTo(first);
  }
}
