package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.Sound;
import org.junit.jupiter.api.Test;

class IsTileDozeableTest {

  // Top-left corner member tile of the 3x3 residential zone building rooted at RESCLR.
  // It has no "bulldozable" attribute of its own, but is owned by the zone center tile.
  private static final int ZONE_MEMBER_TILE = RESCLR - 4;

  @Test
  void isDozeableWhenTileIsMarkedBulldozable() {
    assertThat(toolEffect(RUBBLE, DIRT).isTileDozeable()).isTrue();
  }

  @Test
  void isNotDozeableWhenTileIsNotBulldozableAndHasNoOwner() {
    assertThat(toolEffect(DIRT, DIRT).isTileDozeable()).isFalse();
  }

  @Test
  void isNotDozeableWhenOwnedZoneCenterIsStillIntact() {
    // the owner tile at the expected relative position still matches the zone center tile
    assertThat(toolEffect(ZONE_MEMBER_TILE, RESCLR).isTileDozeable()).isFalse();
  }

  @Test
  void isDozeableWhenOwnedZoneCenterHasBeenDestroyed() {
    // the owner tile at the expected relative position no longer matches the zone center tile
    assertThat(toolEffect(ZONE_MEMBER_TILE, DIRT).isTileDozeable()).isTrue();
  }

  /**
   * Builds a {@link ToolContext} stub returning {@code myTile} for the tile itself (0,0), and
   * {@code baseTile} for any other queried position (used by the owner-tile check).
   */
  private static ToolContext toolEffect(int myTile, int baseTile) {
    return new ToolContext() {
      @Override
      public int getTile(int dx, int dy) {
        return dx == 0 && dy == 0 ? myTile : baseTile;
      }

      @Override
      public void block(int dx, int dy, PlacementProblem problem) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void makeSound(int dx, int dy, Sound sound) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void setTile(int dx, int dy, int tileValue) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void spend(int amount) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void setToolResult(ToolResult tr) {
        throw new UnsupportedOperationException();
      }
    };
  }
}
