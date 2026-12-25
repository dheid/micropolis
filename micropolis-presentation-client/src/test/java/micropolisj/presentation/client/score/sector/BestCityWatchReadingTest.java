package micropolisj.presentation.client.score.sector;

import static micropolisj.presentation.client.score.sector.RivalFixtures.rival;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.bestcity.Lead;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Following a city while the file of the results is still being read. */
class BestCityWatchReadingTest {

  private final LaterList list = new LaterList();
  private final WatchedSectors city = new WatchedSectors(list);

  @BeforeEach
  void keepOneResult() {
    list.getScores().add(rival(1, 100));
  }

  @Test
  void followsACityBeforeTheListIsRead() {
    city.followed(300);

    assertThat(city.getRow().line()).isEmpty();
  }

  @Test
  void showsTheRowOnceTheListIsRead() {
    city.followed(300);

    list.answer(0);

    assertThat(city.getRow().line()).contains(new Lead(200));
  }

  @Test
  void writesNoLineForASectorThatEndsBeforeTheListIsRead() {
    city.followed(1, 2, 3, 4).close(500);

    assertThat(city.lines()).isEmpty();
  }

  @Test
  void ignoresTheAnswerForTheCityBefore() {
    city.followed(300);
    city.followed(400);

    list.answer(0);

    assertThat(city.getRow().line()).isEmpty();
  }
}
