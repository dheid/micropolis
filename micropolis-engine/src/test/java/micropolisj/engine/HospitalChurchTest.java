package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.CHURCH;
import static micropolisj.engine.map.TileConstants.HOSPITAL;
import static micropolisj.engine.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HospitalChurchTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  private static void scanRepeatedly(HospitalChurch zone, int times) {
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  @Test
  void hospitalIsCounted() {
    Micropolis city = cityWith(17, HOSPITAL);

    new HospitalChurch(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.HOSPITAL)).isEqualTo(1);
  }

  @Test
  void hospitalIsNotCountedAsChurch() {
    Micropolis city = cityWith(18, HOSPITAL);

    new HospitalChurch(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.CHURCH)).isZero();
  }

  @Test
  void churchIsCounted() {
    Micropolis city = cityWith(19, CHURCH);

    new HospitalChurch(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.CHURCH)).isEqualTo(1);
  }

  @Test
  void churchIsNotCountedAsHospital() {
    Micropolis city = cityWith(20, CHURCH);

    new HospitalChurch(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.HOSPITAL)).isZero();
  }

  @Test
  void surplusHospitalIsEventuallyReplacedByHouses() {
    Micropolis city = cityWith(21, HOSPITAL);

    city.getCounting().count(CensusCounter.HOSPITAL);
    city.getCounting().assessNeeds();

    scanRepeatedly(new HospitalChurch(city), MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(RESCLR);
  }

  @Test
  void surplusChurchIsEventuallyReplacedByHouses() {
    Micropolis city = cityWith(22, CHURCH);

    city.getCounting().count(CensusCounter.CHURCH);
    city.getCounting().assessNeeds();

    scanRepeatedly(new HospitalChurch(city), MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(RESCLR);
  }
}
