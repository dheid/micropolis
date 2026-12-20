package micropolisj.gameplay;

import static micropolisj.gameplay.statistics.ChronicleEvent.TORNADO;
import static micropolisj.gameplay.statistics.ChronicleEvent.TOWN;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class LoadedChronicleTest {

  /** The length of a city in the classic layout, without the sections that keep the chronicle. */
  private static final int CLASSIC_LENGTH = 27_120;

  private final City city = TownFixture.flatCity(1);

  private static City loaded(byte[] file) throws IOException {
    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(file));
    return loaded;
  }

  private City loadedFromAnOldFile() throws IOException {
    return loaded(Arrays.copyOf(city.getStorage().toBytes(), CLASSIC_LENGTH));
  }

  private static List<ChronicleEntry> entriesAfterWeeks(City of, int weeks) {
    while (of.getSimulation().time().getCityTime() < weeks) {
      TownFixture.tick(of, 1);
    }
    return of.getHistory().getChronicle().getEntries();
  }

  @Test
  void showsTheTownAndTheDisasterAfterSavingAndLoading() throws IOException {
    city.getCityEvents().cityMessage(MicropolisMessage.POP_2K_REACHED, null);
    city.getDisasters().tornado();

    assertThat(loaded(city.getStorage().toBytes()).getHistory().getChronicle().getEntries())
        .containsExactly(new ChronicleEntry(TOWN, 0), new ChronicleEntry(TORNADO, 0));
  }

  @Test
  void anOldFileLoadsWithAnEmptyChronicle() throws IOException {
    city.getDisasters().tornado();

    assertThat(loadedFromAnOldFile().getHistory().getChronicle().getEntries()).isEmpty();
  }

  @Test
  void anOldFileRecordsNothingThatItsCityHadAlready() throws IOException {
    TownFixture.buildOk(city, MicropolisTool.AIRPORT, 40, 40);

    assertThat(entriesAfterWeeks(loadedFromAnOldFile(), 9)).isEmpty();
  }

  @Test
  void anOldFileRecordsNoMilestoneOfItsSizeAgain() throws IOException {
    city.getEvaluation().setCityClass(2);
    City old = loadedFromAnOldFile();

    old.getCityEvents().cityMessage(MicropolisMessage.POP_2K_REACHED, null);

    assertThat(old.getHistory().getChronicle().getEntries()).isEmpty();
  }

  @Test
  void anOtherCityReplacesTheChronicle() throws IOException {
    byte[] quiet = city.getStorage().toBytes();
    City played = TownFixture.flatCity(2);
    played.getDisasters().tornado();

    played.getStorage().open(new ByteArrayInputStream(quiet));

    assertThat(played.getHistory().getChronicle().getEntries()).isEmpty();
  }
}
