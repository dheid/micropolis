package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.maplook.GraphicsSet;
import org.junit.jupiter.api.Test;

/** Where on the map and with which pictures woods show their edges, and which variant of them. */
class WoodEdgesOnTheMapTest {
  private static TileView modern(TileView city) {
    return WoodEdges.shownWith(GraphicsSet.modern(), city);
  }

  @Test
  void showsTheSecondVariantOfAnEdgeOnEveryOtherTile() {
    TileView shown = modern(new SketchedTiles("RRRR", "WWWW", "WWWW"));

    assertThat(shown.getTile(2, 1)).isEqualTo((char) 21);
  }

  @Test
  void showsTheSecondVariantOfAnEndOnEveryOtherTile() {
    TileView shown = modern(new SketchedTiles("RRRR", "WWWW", "RRRR"));

    assertThat(shown.getTile(2, 1)).isEqualTo(TileConstants.LAST_WOOD_END);
  }

  @Test
  void endsAtTheBorderOfTheMapAsAGeneratedWoodDoes() {
    TileView shown = modern(new SketchedTiles("WWW", "WWW"));

    assertThat(shown.getTile(1, 1)).isEqualTo((char) 33);
  }

  @Test
  void showsTheTilesOfTheCityUnchangedWithTheClassicPictures() {
    TileView city = new SketchedTiles("WR");

    assertThat(WoodEdges.shownWith(GraphicsSet.classic(), city)).isSameAs(city);
  }

  @Test
  void showsTheEdgesWithTheModernPictures() {
    TileView shown = modern(new SketchedTiles("WR"));

    assertThat(shown.getTile(0, 0)).isEqualTo(TileConstants.WOOD_ENDS);
  }
}
