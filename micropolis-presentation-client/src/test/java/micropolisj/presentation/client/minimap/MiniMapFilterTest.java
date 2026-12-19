package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.FilterValue;
import micropolisj.foundation.view.ValueRange;
import micropolisj.foundation.view.ZoneFilter;
import org.junit.jupiter.api.Test;

class MiniMapFilterTest {
  private static final ZoneFilter SOME_CRIME =
      ZoneFilter.open().with(FilterValue.CRIME, new ValueRange(1, 250));

  private final MiniMapModel model =
      new MiniMapModel(FixedMap.uniform((char) 0), new FakeViewport());
  private final AtomicInteger changes = new AtomicInteger();

  @Test
  void startsWithAFilterThatLetsEverythingThrough() {
    assertThat(model.getFilter()).isEqualTo(ZoneFilter.open());
  }

  @Test
  void keepsAChosenFilter() {
    model.setFilter(SOME_CRIME);

    assertThat(model.getFilter()).isEqualTo(SOME_CRIME);
  }

  @Test
  void reportsAChosenFilter() {
    model.subscribe(changes::incrementAndGet);

    model.setFilter(SOME_CRIME);

    assertThat(changes).hasValue(1);
  }

  @Test
  void staysSilentWhenTheFilterStays() {
    model.subscribe(changes::incrementAndGet);

    model.setFilter(ZoneFilter.open());

    assertThat(changes).hasValue(0);
  }

  private static MiniMapCell filtered(char tile, int crime) {
    ZoneFilter highCrime =
        ZoneFilter.open()
            .with(FilterValue.CRIME, new ValueRange(100, FilterValue.CRIME.getHighest()));
    return MiniMapScene.cellAt(
        FixedMap.measured(tile, crime), MapState.FILTER_OVERLAY, highCrime, 1, 1);
  }

  @Test
  void theZoneFilterMapHidesABuildingItRejects() {
    assertThat(filtered(HOSPITAL, 99)).isEqualTo(MiniMapCell.ofTile(DIRT));
  }

  @Test
  void theZoneFilterMapShowsABuildingItAccepts() {
    assertThat(filtered(HOSPITAL, 100)).isEqualTo(MiniMapCell.ofTile(HOSPITAL));
  }

  @Test
  void theZoneFilterMapKeepsTheTerrain() {
    assertThat(filtered(WOODS, 0)).isEqualTo(MiniMapCell.ofTile(WOODS));
  }
}
