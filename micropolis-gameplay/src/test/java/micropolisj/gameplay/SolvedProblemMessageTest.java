package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A police station that ends the crime of a town earns the mayor one message. */
class SolvedProblemMessageTest {
  private static final int YEAR = 700;

  @Test
  void praisesTheEndOfCrimeExactlyOnce() {
    City city = TownFixture.town(7);
    MessageRecorder recorder = new MessageRecorder();
    city.getCityEvents().subscribe(recorder);
    TownFixture.tick(city, 8 * YEAR);
    // a second road, so that the police stations below the power line have both
    for (int x = 20; x < 60; x++) {
      TownFixture.buildOk(city, MicropolisTool.ROADS, x, 29);
    }
    for (int x = 24; x < 60; x += 4) {
      TownFixture.buildOk(city, MicropolisTool.POLICE, x, 27);
    }
    TownFixture.tick(city, 20 * YEAR);

    assertThat(recorder.getMessages())
        .filteredOn(MicropolisMessage.CRIME_SOLVED_BY_POLICE::equals)
        .hasSize(1);
  }
}
