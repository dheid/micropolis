package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** When the districts of the small map are computed. */
class ShownSearchTest {
  private static final int MONTH = 4;

  private final DistrictCity city = new DistrictCity();
  private final MiniMapSearches searches = new MiniMapSearches();
  private final ShownSearch<MiniMapShade> districts = searches.getDistricts();
  private final AtomicInteger week = new AtomicInteger();
  private final AtomicInteger redraws = new AtomicInteger();
  private List<MiniMapShade> first = List.of();

  @BeforeEach
  void choose() {
    districts.setCityTime(week::get);
    districts.setListener(redraws::incrementAndGet);
    searches.follow(city.source(), MapState.DISTRICT_OVERLAY, GameMode.MODERN);
    first = districts.getFound();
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
    searches.follow(city.source(), MapState.ALL, GameMode.MODERN);

    assertThat(districts.getFound()).isEmpty();
  }

  @Test
  void waitsForTheNextMonth() {
    buildRail();

    city.report();

    assertThat(districts.getFound()).isNotEmpty().isSameAs(first);
  }

  @Test
  void computesThemAgainOnceTheMonthPassed() {
    buildRail();
    week.set(MONTH);

    city.report();

    assertThat(districts.getFound()).isNotEqualTo(first);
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

    assertThat(districts.getFound()).isNotEmpty().isSameAs(first);
  }

  @Test
  void asksForNoRedrawWhenNoTileChanged() {
    week.set(MONTH);

    city.report();

    assertThat(List.of(redraws.get(), districts.getFound().size()))
        .containsExactly(0, DistrictCity.HEIGHT * (DistrictCity.WIDTH - 1));
  }

  @Test
  void computesThemAtOnceWhenTheMapIsReplaced() {
    buildRail();

    city.replaceMap();

    assertThat(districts.getFound()).isNotEqualTo(first);
  }
}
