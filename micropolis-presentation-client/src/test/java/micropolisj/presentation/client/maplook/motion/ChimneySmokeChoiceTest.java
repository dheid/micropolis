package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/**
 * At which chimneys of a district with more than the smoke serves the smoke shows: a block of ten
 * by ten from column 5 and row 5, in a view of twenty by twenty tiles.
 */
class ChimneySmokeChoiceTest {
  private static final int COAL_SMOKE = 916;
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final int SCROLL_TILES = 4;

  private final SmokeMap map = new SmokeMap(2 * VIEW_TILES, VIEW_TILES);
  private final MapView view = new MapView(2 * VIEW_TILES, VIEW_TILES, TILE_SIZE);
  private final ChimneySmoke smoke = new ChimneySmoke(() -> map, view, new Random(1));

  ChimneySmokeChoiceTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
    for (int i = 0; i < 100; i++) {
      map.set(5 + i % 10, 5 + i / 10, COAL_SMOKE);
    }
  }

  private void scroll() {
    view.scrollBy(SCROLL_TILES * TILE_SIZE, 0);
  }

  @Test
  void smokesAtAChimneyNearTheMiddle() {
    smoke.takeStock(true);

    assertThat(smoke.smokesAt(9, 9)).isTrue();
  }

  @Test
  void leavesOutAChimneyBeyondTheNearest() {
    smoke.takeStock(true);

    assertThat(smoke.smokesAt(5, 5)).isFalse();
  }

  @Test
  void choosesForTheViewThatIsShownNowBeforeTheSmokeMoved() {
    smoke.advance(ChimneySmoke.PUFF_MILLIS);
    scroll();

    smoke.takeStock(true);

    assertThat(smoke.smokesAt(14, 9)).isTrue();
  }

  @Test
  void keepsSmokingWhereAPuffIsStillInTheAir() {
    smoke.advance(ChimneySmoke.PUFF_MILLIS);
    scroll();

    smoke.takeStock(true);

    assertThat(smoke.smokesAt(7, 9)).isTrue();
  }

  @Test
  void endsSmokingWhereTheLastPuffOfALeftChimneyIsGone() {
    smoke.advance(ChimneySmoke.PUFF_MILLIS);
    scroll();
    smoke.advance(ChimneySmoke.LIFE_MILLIS);

    smoke.takeStock(true);

    assertThat(smoke.smokesAt(7, 9)).isFalse();
  }

  @Test
  void choosesNoChimneyWhilePaused() {
    smoke.takeStock(false);

    assertThat(smoke.smokesAt(9, 9)).isFalse();
  }

  @Test
  void keepsThePuffsInTheAirWhilePaused() {
    smoke.advance(ChimneySmoke.PUFF_MILLIS);

    smoke.takeStock(false);

    assertThat(smoke.smokesAt(9, 9)).isTrue();
  }

  @Test
  void tellsThatThePuffsOfALeftChimneyEnded() {
    smoke.advance(ChimneySmoke.PUFF_MILLIS);
    scroll();
    smoke.takeStock(true);

    smoke.advance(ChimneySmoke.LIFE_MILLIS);

    assertThat(smoke.getTrailsEnded()).isEqualTo(1);
  }

  @Test
  void tellsNothingWhilePuffsOfTheChosenChimneysEnd() {
    smoke.advance(ChimneySmoke.PUFF_MILLIS);
    smoke.takeStock(true);

    for (int i = 0; i < 10; i++) {
      smoke.advance(ChimneySmoke.PUFF_MILLIS);
    }

    assertThat(smoke.getTrailsEnded()).isZero();
  }
}
