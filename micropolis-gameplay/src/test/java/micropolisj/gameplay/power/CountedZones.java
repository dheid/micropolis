package micropolisj.gameplay.power;

import static micropolisj.foundation.map.TileConstants.RESCLR;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.PlacedMessages;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;

/** A modern city with one dark zone on its map, whose weekly counts a test dictates. */
final class CountedZones {

  static final int ZONES = 20;
  static final int ROW = 10;

  private final CityParts parts = TownFixture.flatParts(1);
  private final PlacedMessages messages = new PlacedMessages();

  CountedZones() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getCityEvents().subscribe(messages);
    addDarkZone(30);
  }

  void addDarkZone(int x) {
    parts.getMap().setTile(x, ROW, RESCLR);
  }

  /** A week whose scan counted so many zones with and without power. */
  void week(int powered, int unpowered) {
    parts.getCensus().clear();
    parts.getCensus().add(CensusCounter.POWERED_ZONE, powered);
    parts.getCensus().add(CensusCounter.UNPOWERED_ZONE, unpowered);
    parts.getPowerGrid().getLossNotice().watch(parts.getCensus());
  }

  /** A week for each number of dark zones among the {@value #ZONES}. */
  void weeksWithDark(int... dark) {
    for (int unpowered : dark) {
      week(ZONES - unpowered, unpowered);
    }
  }

  List<CityLocation> places() {
    return List.copyOf(messages.getPlaces());
  }
}
