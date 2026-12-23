package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.maplook.GraphicsSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Woods end inside their own tile wherever something else lies beside them. */
class WoodEdgesTest {
  private static TileView modern(TileView city) {
    return WoodEdges.shownWith(GraphicsSet.modern(), city);
  }

  /** The tile shown in the middle of a map of three by three tiles. */
  private static int middleOf(String... rows) {
    return modern(new SketchedTiles(rows)).getTile(1, 1);
  }

  @ParameterizedTest
  @CsvSource({
    "WWW, WWW, WWW, 37",
    "WRW, WWW, WWW, 29",
    "WWW, WWR, WWW, 31",
    "WWW, WWW, WRW, 33",
    "WWW, RWW, WWW, 35",
    "WRW, WWR, WWW, 30",
    "WWW, WWR, WRW, 32",
    "WWW, RWW, WRW, 34",
    "WRW, RWW, WWW, 36",
    "WPW, WWW, WWW, 29",
  })
  void endsWithTheEdgePieceBesideARoadOrAPark(String north, String row, String south, int piece) {
    assertThat(middleOf(north, row, south)).isEqualTo(piece);
  }

  @ParameterizedTest
  @CsvSource({
    "WRW, RWR, WRW, 1160",
    "WWW, RWR, WRW, 1161",
    "WRW, RWW, WRW, 1162",
    "WRW, RWR, WWW, 1163",
    "WRW, WWR, WRW, 1164",
    "WWW, RWR, WWW, 1165",
    "WRW, WWW, WRW, 1166",
  })
  void endsWithAPieceOfItsOwnBetweenTwoRoads(String north, String row, String south, int piece) {
    assertThat(middleOf(north, row, south)).isEqualTo(piece);
  }

  @Test
  void leavesEveryOtherTileAsItIs() {
    assertThat(middleOf("WWW", "WRW", "WWW")).isEqualTo(TileConstants.ROADS);
  }
}
