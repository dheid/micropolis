package micropolisj.presentation.client.map;

import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileLoops;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import org.junit.jupiter.api.Test;

/** What a view needs to find the image of a loop itself: the frame and the phase of each place. */
class AnimatedTilesPhaseTest {
  private final CityMap city = new City(new Random(1)).getCityMap();
  private final AnimatedTiles shown = new AnimatedTiles(city);

  private void showFrames(int frames) {
    for (int frame = 0; frame < frames; frame++) {
      shown.showNextFrame();
    }
  }

  // the image of a place from what stays the same while the loops run
  private char imageFromPhase(int x, int y) {
    return (char)
        TileLoops.imageAfter(city.getTile(x, y), shown.frameInPeriod() + shown.phaseAt(x, y));
  }

  @Test
  void givesThePhaseOfALoopThatStartedLater() {
    showFrames(3);
    city.setTile(5, 5, FOUNTAIN);
    shown.restart(5, 5);
    showFrames(2 * TileLoops.period() + 1);

    assertThat(imageFromPhase(5, 5)).isEqualTo(shown.getTile(5, 5));
  }

  @Test
  void countsTheFramesWithinThePeriodOfAllLoops() {
    showFrames(TileLoops.period() + 1);

    assertThat(shown.frameInPeriod()).isEqualTo(1);
  }

  @Test
  void givesAStillTileNoPhase() {
    showFrames(1);

    assertThat(shown.phaseAt(0, 0)).isZero();
  }
}
