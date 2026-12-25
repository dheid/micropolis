package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.checkpoint.CheckpointCodec;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunStates;
import org.junit.jupiter.api.Test;

/** A city that is saved and loaded goes on with its run. */
class RunStorageTest {

  private final City city = TownFixture.town(4);

  RunStorageTest() {
    city.getRun().begin(RunStates.fresh());
    TownFixture.tick(city, 2000);
  }

  private static City loaded(byte[] file) throws IOException {
    City other = new City(new Random(2));
    other.getStorage().open(new ByteArrayInputStream(file));
    return other;
  }

  @Test
  void aLoadedCityHasTheRunOfTheSavedOne() throws IOException {
    assertThat(loaded(city.getStorage().toBytes()).getRun().getState())
        .isEqualTo(city.getRun().getState());
  }

  @Test
  void loadingACityWithoutARunEndsTheRunOfTheCityBefore() throws IOException {
    city.getStorage().open(new ByteArrayInputStream(TownFixture.town(1).getStorage().toBytes()));

    assertThat(city.getRun().getState()).isEmpty();
  }

  @Test
  void aCheckpointFileKeepsTheRun() throws IOException {
    CityCheckpoint moment = city.getStorage().getCheckpoints().capture();
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    CheckpointCodec.write(moment, new DataOutputStream(bytes));

    CityCheckpoint read =
        CheckpointCodec.read(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));

    assertThat(read.values().run()).isEqualTo(city.getRun().getState().orElseThrow());
  }

  @Test
  void aCityWithoutARunGetsNoneFromACheckpoint() {
    CityCheckpoint moment = city.getStorage().getCheckpoints().capture();
    City other = new City(new Random(2));

    other.getStorage().getCheckpoints().restore(moment);

    assertThat(other.getRun().getState()).isEmpty();
  }

  @Test
  void aLaterMomentBringsItsYears() {
    CityCheckpoint early = city.getStorage().getCheckpoints().capture();
    TownFixture.tick(city, 2000);
    CityCheckpoint late = city.getStorage().getCheckpoints().capture();
    RunState atTheEnd = city.getRun().getState().orElseThrow();
    city.getStorage().getCheckpoints().restore(early);

    city.getStorage().getCheckpoints().restore(late);

    assertThat(city.getRun().getState().orElseThrow().years()).isEqualTo(atTheEnd.years());
  }

  @Test
  void anAidUsedAfterTheMomentSurvivesGoingBack() {
    CityCheckpoint moment = city.getStorage().getCheckpoints().capture();
    city.getRun().fundsKeywordUsed();

    city.getStorage().getCheckpoints().restore(moment);

    assertThat(city.getRun().getState().orElseThrow().aids())
        .isEqualTo(Set.of(RunAid.FUNDS_KEYWORD, RunAid.WENT_BACK));
  }
}
