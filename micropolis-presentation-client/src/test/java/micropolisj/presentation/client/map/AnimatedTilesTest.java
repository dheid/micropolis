package micropolisj.presentation.client.map;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AnimatedTilesTest {
  private final CityMap city = new City(new Random(1)).getCityMap();
  private final AnimatedTiles shown = new AnimatedTiles(city);

  @BeforeEach
  void placeAFountain() {
    city.setTile(2, 3, FOUNTAIN);
  }

  @Test
  void showsTheTileOfTheCityAtFirst() {
    assertThat(shown.getTile(2, 3)).isEqualTo(FOUNTAIN);
  }

  @Test
  void showsTheNextImageInTheNextFrame() {
    shown.showNextFrame();

    assertThat(shown.getTile(2, 3)).isEqualTo((char) (FOUNTAIN + 1));
  }

  @Test
  void neverChangesTheCity() {
    shown.showNextFrame();

    assertThat(city.getTile(2, 3)).isEqualTo(FOUNTAIN);
  }

  @Test
  void startsTheLoopOfATileWhenItIsPlaced() {
    shown.showNextFrame();
    city.setTile(5, 5, FOUNTAIN);
    shown.restart(5, 5);

    shown.showNextFrame();

    assertThat(shown.getTile(5, 5)).isEqualTo((char) (FOUNTAIN + 1));
  }

  @Test
  void keepsTheOtherLoopsRunningWhenATileIsPlaced() {
    shown.showNextFrame();
    shown.restart(5, 5);

    shown.showNextFrame();

    assertThat(shown.getTile(2, 3)).isEqualTo((char) (FOUNTAIN + 2));
  }

  @Test
  void startsEveryLoopOfAnotherMap() {
    shown.showNextFrame();

    shown.restartAll();

    assertThat(shown.getTile(2, 3)).isEqualTo(FOUNTAIN);
  }

  @Test
  void tellsALoopFromAStillTile() {
    assertThat(shown)
        .returns(true, it -> it.isLooping(2, 3))
        .returns(false, it -> it.isLooping(0, 0));
  }

  @Test
  void isOtherwiseTheMapOfTheCity() {
    city.setTilePower(0, 0, /* power= */ true);

    assertThat(shown)
        .returns(city.getWidth(), TileView::getWidth)
        .returns(city.getHeight(), TileView::getHeight)
        .returns(DIRT, it -> it.getTile(0, 0))
        .returns(true, it -> it.isTilePowered(0, 0))
        .returns(false, it -> it.testBounds(-1, 0));
  }
}
