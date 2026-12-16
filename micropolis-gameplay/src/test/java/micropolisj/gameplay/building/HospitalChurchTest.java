package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class HospitalChurchTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  private static void scanRepeatedly(HospitalChurch zone, int times) {
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  @Test
  void hospitalIsCounted() {
    CityParts parts = cityWith(17, HOSPITAL);

    new HospitalChurch(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.HOSPITAL)).isEqualTo(1);
  }

  @Test
  void hospitalIsNotCountedAsChurch() {
    CityParts parts = cityWith(18, HOSPITAL);

    new HospitalChurch(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.CHURCH)).isZero();
  }

  @Test
  void churchIsCounted() {
    CityParts parts = cityWith(19, CHURCH);

    new HospitalChurch(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.CHURCH)).isEqualTo(1);
  }

  @Test
  void churchIsNotCountedAsHospital() {
    CityParts parts = cityWith(20, CHURCH);

    new HospitalChurch(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.HOSPITAL)).isZero();
  }

  @Test
  void surplusHospitalIsEventuallyReplacedByHouses() {
    CityParts parts = cityWith(21, HOSPITAL);

    parts.getCensus().count(CensusCounter.HOSPITAL);
    parts.getCensus().assessNeeds();

    scanRepeatedly(new HospitalChurch(parts), MANY_SCANS);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(RESCLR);
  }

  @Test
  void surplusChurchIsEventuallyReplacedByHouses() {
    CityParts parts = cityWith(22, CHURCH);

    parts.getCensus().count(CensusCounter.CHURCH);
    parts.getCensus().assessNeeds();

    scanRepeatedly(new HospitalChurch(parts), MANY_SCANS);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(RESCLR);
  }
}
