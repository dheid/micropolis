package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.FLOOD;
import static micropolisj.foundation.map.TileConstants.RUBBLE;

import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.FlatParts;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;

/** A zone in a flat modern city that fire or water reaches, with scripted draws. */
final class RuinedTown {

  static final int X = 32;
  static final int Y = 32;

  private static final int FIRE_TILES = 8;

  private RuinedTown() {}

  static void switchRegrowth(CityParts parts, boolean on) {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.RUINED_ZONES_REGROW, on);
    parts.getSettings().switchRule(CityRule.WIND_SPREADS_FIRE, /* on= */ false);
  }

  static CityParts with(ScriptedDraws draws, char center, boolean rule) {
    CityParts parts = FlatParts.drawing(draws);
    switchRegrowth(parts, rule);
    ZoneTown.set(parts.getMap(), X, Y, center);
    return parts;
  }

  /** Burns the tile south of the center, whose first pick is its northern neighbor. */
  static CityParts burnt(ScriptedDraws draws, char center, boolean rule) {
    CityParts parts = with(draws, center, rule);
    parts.getMap().setTile(X, Y + 1, FIRE);
    new FireSpread(parts).burn(X, Y + 1);
    return parts;
  }

  /** Floods from the tile south of the center, whose first pick is its northern neighbor. */
  static CityParts flooded(ScriptedDraws draws, char center, boolean rule) {
    CityParts parts = with(draws, center, rule);
    parts.getDisasters().setFloodCnt(1);
    parts.getMap().setTile(X, Y + 1, FLOOD);
    new FloodSpread(parts).flow(X, Y + 1);
    return parts;
  }

  /** Turns every fire around a zone into rubble, as burning out does. */
  static void burnOut(CityMap map, int x, int y) {
    for (int ny = y - 3; ny <= y + 2; ny++) {
      for (int nx = x - 3; nx <= x + 3; nx++) {
        if (map.getTile(nx, ny) >= FIRE && map.getTile(nx, ny) < FIRE + FIRE_TILES) {
          map.setTile(nx, ny, RUBBLE);
        }
      }
    }
  }

  static int center(CityParts parts) {
    return parts.getMap().getTile(X, Y);
  }
}
