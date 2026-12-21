package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Random;
import java.util.zip.GZIPInputStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Checkpoints that earlier games wrote: every layout has a fixture, a checkpoint of {@link
 * BusyCities#town()} as the game that introduced the layout wrote it. The fixtures of the layouts
 * up to {@link StateLayout#VISITS} come from timeline files of the first format, which do not name
 * the layout. The fixture of a new layout is the {@link CheckpointCodec#write written} checkpoint
 * of that town after 400 ticks, {@link BusyCities#strike} and 30 more ticks, compressed with gzip.
 */
class EarlierLayoutsTest {

  private static final int X = 30;
  private static final int Y = 30;

  static byte[] fixture(StateLayout layout) throws IOException {
    String name = "layout-" + layout.getNumber() + ".checkpoint.gz";
    try (InputStream compressed = EarlierLayoutsTest.class.getResourceAsStream(name);
        InputStream in = new GZIPInputStream(compressed)) {
      return in.readAllBytes();
    }
  }

  static CityCheckpoint read(StateLayout layout) throws IOException {
    DataInputStream in = new DataInputStream(new ByteArrayInputStream(fixture(layout)));
    return StateLayout.UNNUMBERED.contains(layout)
        ? CheckpointCodec.readWithoutLayout(in)
        : CheckpointCodec.read(in);
  }

  @ParameterizedTest
  @EnumSource(StateLayout.class)
  void readsTheCheckpointOfEveryLayout(StateLayout layout) throws IOException {
    assertThat(read(layout).layout()).isEqualTo(layout);
  }

  @Test
  void aCheckpointFromBeforeTheVisitsRestoresACityWithoutVisits() throws IOException {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getScans().getVisits().addVisit(X, Y);

    city.getStorage().getCheckpoints().restore(read(StateLayout.STATION_LISTS));

    assertThat(parts.getScans().getVisits().valueAt(X, Y)).isZero();
  }

  @Test
  void aCheckpointFromBeforeTheTripCensusRestoresACityWithoutTrips() throws IOException {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getCensus().getTrips().record(1);
    parts.getCensus().getTrips().closeYear();

    city.getStorage().getCheckpoints().restore(read(StateLayout.TRAFFIC_TREND));

    assertThat(city.getCensus().getTrips().getArrivedPercent()).isEmpty();
  }

  @Test
  void aCheckpointFromBeforeTheTrafficHistoryRestoresAnEmptySeries() throws IOException {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getHistory().getTraffic()[0] = 99;

    city.getStorage().getCheckpoints().restore(read(StateLayout.TRIP_CENSUS));

    assertThat(parts.getHistory().getTraffic()).containsOnly(0);
  }

  @Test
  void aCheckpointFromBeforeTheTripHistoryRestoresACityWithoutAYearBefore() throws IOException {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getCensus().getTrips().record(1);
    parts.getCensus().getTrips().closeYear();
    parts.getCensus().getTrips().closeYear();

    city.getStorage().getCheckpoints().restore(read(StateLayout.TRAFFIC_HISTORY));

    assertThat(city.getCensus().getTrips().getArrivedPercentBefore()).isEmpty();
  }

  @Test
  void aCityOfTheFirstLayoutGoesOnInTheModernMode() throws IOException {
    City city = new City(new Random(1));
    city.getStorage().getCheckpoints().restore(read(StateLayout.TIMELINES));
    city.getSettings().setMode(GameMode.MODERN);

    assertThatCode(() -> TownFixture.tick(city, 64)).doesNotThrowAnyException();
  }

  @Test
  void anEarlierLayoutIsWrittenAgainAsItIs() throws IOException {
    CityCheckpoint earlier = read(StateLayout.STATION_LISTS);

    assertThat(CheckpointCodecTest.read(CheckpointCodecTest.bytes(earlier))).isEqualTo(earlier);
  }

  @Test
  void rejectsACheckpointWithoutLayoutThatFitsNone() throws IOException {
    CityCheckpoint checkpoint = read(StateLayout.TIMELINES);
    CityCheckpoint cut =
        new CityCheckpoint(
            checkpoint.randomSeed(),
            checkpoint.values(),
            checkpoint.layout(),
            checkpoint.state().subArray(0, 100));
    byte[] written = CheckpointCodecTest.bytes(cut);
    // without the number of the layout, as the first timeline files kept it
    byte[] unnumbered = Arrays.copyOfRange(written, Integer.BYTES, written.length);

    assertThatExceptionOfType(CityFileFormatException.class)
        .isThrownBy(() ->
            CheckpointCodec.readWithoutLayout(
                new DataInputStream(new ByteArrayInputStream(unnumbered))));
  }
}
