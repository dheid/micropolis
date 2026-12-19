package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.junit.jupiter.api.Test;

/** The history of a loaded city is dated in the city's own time, so its graphs show its years. */
class LoadedHistoryTest {

  @Test
  void datesTheHistoryAtTheTimeOfTheLoadedCity() throws IOException {
    City saved = TownFixture.town(5);
    TownFixture.tick(saved, 60_000);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    saved.getStorage().save(bytes);
    City opened = TownFixture.flatCity(5);

    opened.getStorage().open(new ByteArrayInputStream(bytes.toByteArray()));

    assertThat(opened.getHistory().getCityTime())
        .isEqualTo(saved.getSimulation().time().getCityTime());
  }
}
