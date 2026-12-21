package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.AIRPORT;
import static micropolisj.foundation.map.TileConstants.FULLSTADIUM;
import static micropolisj.foundation.map.TileConstants.PORT;
import static micropolisj.foundation.map.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.api.Test;

class WorkingLandmarksCountTest {

  private static final int X = ZoneTown.X;
  private static final int Y = ZoneTown.Y;

  private static CityParts dark(char centerTile) {
    CityParts parts = TownFixture.flatParts(40);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  @Test
  void aPoweredEmptyStadiumWorks() {
    CityParts parts = ZoneTown.with(41, STADIUM);
    parts.getCensus().clear();

    new EmptyStadium(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.WORKING_STADIUM)).isEqualTo(1);
  }

  @Test
  void aPoweredFullStadiumWorks() {
    CityParts parts = ZoneTown.with(42, FULLSTADIUM);
    parts.getCensus().clear();

    new FullStadium(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.WORKING_STADIUM)).isEqualTo(1);
  }

  @Test
  void aPoweredSeaportWorks() {
    CityParts parts = ZoneTown.with(43, PORT);
    parts.getCensus().clear();

    new Seaport(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.WORKING_SEAPORT)).isEqualTo(1);
  }

  @Test
  void aPoweredAirportWorks() {
    CityParts parts = ZoneTown.with(44, AIRPORT);
    parts.getCensus().clear();

    new Airport(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.WORKING_AIRPORT)).isEqualTo(1);
  }

  @Test
  void aDarkStadiumStillCountsButDoesNotWork() {
    CityParts parts = dark(STADIUM);

    new EmptyStadium(parts).processTile(X, Y);

    assertThat(
            new int[] {
              parts.getCensus().get(CensusCounter.STADIUM),
              parts.getCensus().get(CensusCounter.WORKING_STADIUM)
            })
        .containsExactly(1, 0);
  }
}
