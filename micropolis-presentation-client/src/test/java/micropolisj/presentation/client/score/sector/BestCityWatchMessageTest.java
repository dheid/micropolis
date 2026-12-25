package micropolisj.presentation.client.score.sector;

import static micropolisj.presentation.client.score.sector.RivalFixtures.rival;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The line about a sector of five years that set a record. */
class BestCityWatchMessageTest {

  private final Locale earlier = Locale.getDefault();

  private final WatchedSectors city = new WatchedSectors();

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(earlier);
  }

  private void playFirstSectorAgainstAFlatterRival() {
    Locale.setDefault(Locale.ENGLISH);
    city.getScores().add(rival(1, 0, 80, 160, 240, 320));
    city.followed(0, 100, 200, 300).close(400);
  }

  @Test
  void saysARecordAtTheEndOfTheSector() {
    playFirstSectorAgainstAFlatterRival();

    assertThat(city.lines()).containsExactly("New record for years 1 to 5");
  }

  @Test
  void namesTheYearsOfALaterSector() {
    Locale.setDefault(Locale.ENGLISH);
    city.getScores().add(rival(1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 10));

    city.followed(0, 0, 0, 0, 0, 0, 0, 0, 0).close(500);

    assertThat(city.lines()).containsExactly("New record for years 6 to 10");
  }

  @Test
  void saysItOnceWhenTheSectorIsPlayedAgain() {
    playFirstSectorAgainstAFlatterRival();
    city.getMessages().append("something else");
    city.goBack(3);

    city.close(300, 400);

    assertThat(city.lines()).hasSize(2);
  }

  @Test
  void saysNothingForTheYearsItFoundClosed() {
    city.getScores().add(rival(1, 0, 80, 160, 240, 320));

    city.followed(0, 100, 200, 300, 400).close(500);

    assertThat(city.lines()).isEmpty();
  }

  @Test
  void saysNothingForYearsThatALoadedFileBrings() {
    city.getScores().add(rival(1, 0, 80, 160, 240, 320));
    city.followed(0, 100);

    city.load(0, 100, 200, 300, 400);

    assertThat(city.lines()).isEmpty();
  }

  @Test
  void saysNothingInTheClassicMode() {
    city.setMode(GameMode.CLASSIC);

    playFirstSectorAgainstAFlatterRival();

    assertThat(city.lines()).isEmpty();
  }

  @Test
  void saysNothingWhileTheComparisonIsOff() {
    city.getRow().setOn(false);

    playFirstSectorAgainstAFlatterRival();

    assertThat(city.lines()).isEmpty();
  }

  @Test
  void saysNothingInACityWithoutARun() {
    city.follow().changeOptions();

    assertThat(city.lines()).isEmpty();
  }
}
