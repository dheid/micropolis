package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tool.ReachKind;
import org.junit.jupiter.api.Test;

class MapToolLayerTest {
  private static final CityRect AREA = new CityRect(5, 10, 3, 3);

  private static final Set<CityLocation> ROADS = Set.of(new CityLocation(4, 9));

  private final MapToolLayer layer = new MapToolLayer();

  @Test
  void showsTheCursorInTheColorsOfTheTool() {
    layer.showCursor(AREA, MicropolisTool.RESIDENTIAL, Set.of(new CityLocation(6, 11)));

    assertThat(layer.getCursor())
        .contains(
            new ToolMark(
                CursorArea.covering(AREA),
                ToolCursorPalette.forTool(MicropolisTool.RESIDENTIAL),
                Set.of(new CityLocation(6, 11)),
                Set.of()));
  }

  @Test
  void showsThePlainCursorWithoutATool() {
    layer.showCursor(AREA, null, Set.of());

    assertThat(layer.getCursor().map(ToolMark::colors)).contains(ToolCursorPalette.plain());
  }

  @Test
  void hidesTheCursor() {
    layer.showCursor(AREA, null, Set.of());

    layer.hideCursor();

    assertThat(layer.getCursor()).isEmpty();
  }

  @Test
  void tellsNothingWhenTheSameCursorIsShownAgain() {
    layer.showCursor(AREA, null, Set.of());
    AtomicInteger calls = new AtomicInteger();
    layer.subscribe(calls::incrementAndGet);

    layer.showCursor(AREA, null, Set.of());

    assertThat(calls).hasValue(0);
  }

  @Test
  void keepsTheReachedRoads() {
    layer.showReach(ReachKind.ROADS, ROADS);

    assertThat(layer.getReach()).isEqualTo(ROADS);
  }

  @Test
  void tellsOnceOfNewReachedRoadsAndNotOfEqualOnes() {
    AtomicInteger calls = new AtomicInteger();
    layer.subscribe(calls::incrementAndGet);

    layer.showReach(ReachKind.ROADS, ROADS);
    layer.showReach(ReachKind.ROADS, new HashSet<>(ROADS));

    assertThat(calls).hasValue(1);
  }

  @Test
  void forgetsTheReachedRoadsWithTheCursor() {
    layer.showReach(ReachKind.ROADS, ROADS);

    layer.hideCursor();

    assertThat(layer.getReach()).isEmpty();
  }

  @Test
  void hidesThePreview() {
    layer.hidePreview();

    assertThat(layer.getPreview()).isEqualTo(Optional.empty());
  }
}
