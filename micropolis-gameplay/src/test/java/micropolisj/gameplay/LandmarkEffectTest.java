package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.Landmark;
import org.junit.jupiter.api.Test;

/** A town with all landmarks develops exactly like the same town without them (#265). */
class LandmarkEffectTest {

  private static final int WEEKS = 48;
  private static final int STEPS_PER_WEEK = 16;
  private static final int FIRST_X = 26;
  private static final int GAP = 6;
  private static final int Y = 28;

  private final CityParts plain = playedYear(/* landmarks= */ false);
  private final CityParts decorated = playedYear(/* landmarks= */ true);

  private static CityParts playedYear(boolean landmarks) {
    CityParts parts = TownFixture.townParts(3);
    parts.getSettings().setMode(GameMode.MODERN);
    if (landmarks) {
      // beside the zones, each in a section of the overlays in which nothing else is built
      int x = FIRST_X;
      for (Landmark landmark : Landmark.values()) {
        parts.getMap().setTile(x, Y, landmark.getTile());
        x += GAP;
      }
    }
    TownFixture.tick(new City(parts), WEEKS * STEPS_PER_WEEK);
    return parts;
  }

  private static List<Integer> cells(CityParts parts, Function<CityOverlays, OverlayView> which) {
    OverlayView overlay = which.apply(parts.getScans().getViews());
    return IntStream.range(0, overlay.getColumns() * overlay.getRows())
        .map(i -> overlay.cellAt(i % overlay.getColumns(), i / overlay.getColumns()))
        .boxed()
        .toList();
  }

  @Test
  void leavesTheLandValueAsItIs() {
    assertThat(cells(decorated, CityOverlays::landValue))
        .isEqualTo(cells(plain, CityOverlays::landValue));
  }

  @Test
  void leavesThePollutionAsItIs() {
    assertThat(cells(decorated, CityOverlays::pollution))
        .isEqualTo(cells(plain, CityOverlays::pollution));
  }

  @Test
  void leavesTheCrimeAsItIs() {
    assertThat(cells(decorated, CityOverlays::crime)).isEqualTo(cells(plain, CityOverlays::crime));
  }

  @Test
  void leavesTheDemandAsItIs() {
    assertThat(decorated.getDemand())
        .extracting(DemandView::getResValve, DemandView::getComValve, DemandView::getIndValve)
        .containsExactly(
            plain.getDemand().getResValve(),
            plain.getDemand().getComValve(),
            plain.getDemand().getIndValve());
  }

  @Test
  void keepsTheLandmarksThroughTheYear() {
    assertThat(IntStream.range(0, Landmark.values().length).boxed())
        .extracting(i -> decorated.getMap().getTile(FIRST_X + i * GAP, Y))
        .containsExactlyElementsOf(
            Arrays.stream(Landmark.values()).map(Landmark::getTile).toList());
  }
}
