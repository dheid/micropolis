package micropolisj.presentation.client.title;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.sample.SampleCity;
import org.junit.jupiter.api.Test;

/** The city that lives behind the welcome dialog. */
class TitleCityTest {
  private static final int PROBE_X = 70;
  private static final int PROBE_Y = 20;

  @Test
  void showsTheBerlinOfTheSampleCities() {
    int probe = TitleCity.load().tiles().getTile(PROBE_X, PROBE_Y);

    assertThat(probe).isEqualTo(SampleCity.BERLIN.previewTiles().getTile(PROBE_X, PROBE_Y));
  }

  @Test
  void showsAMapThatIsNotEmpty() {
    int probe = TitleCity.load().tiles().getTile(PROBE_X, PROBE_Y);

    assertThat(probe).isNotEqualTo(0);
  }
}
