package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatusBarCensusTest {
  private final StatusBarModel model = new StatusBarModel();
  private final AtomicInteger calls = new AtomicInteger();

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
    model.subscribe(calls::incrementAndGet);
  }

  @AfterEach
  void restoreEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void tellsSubscribersOnceForTheSameCensus() {
    model.showCensus(new FixedCityTime(0), 100);
    model.showCensus(new FixedCityTime(0), 100);

    assertThat(calls).hasValue(1);
  }

  @Test
  void tellsSubscribersOfANewCityTime() {
    model.showCensus(new FixedCityTime(0), 100);
    model.showCensus(new FixedCityTime(4), 100);

    assertThat(calls).hasValue(2);
  }

  @Test
  void tellsSubscribersOfANewPopulation() {
    model.showCensus(new FixedCityTime(0), 100);
    model.showCensus(new FixedCityTime(0), 200);

    assertThat(calls).hasValue(2);
  }

  @Test
  void showsANewPopulation() {
    model.showCensus(new FixedCityTime(0), 100);
    model.showCensus(new FixedCityTime(0), 200);

    assertThat(model.getPopulation()).isEqualTo("200");
  }

  @Test
  void formatsTheSameCensusAnewInAnotherLanguage() {
    model.showCensus(new FixedCityTime(0), 1_234_567);
    Locale.setDefault(Locale.GERMAN);
    model.showCensus(new FixedCityTime(0), 1_234_567);

    assertThat(model.getPopulation()).isEqualTo("1.234.567");
  }
}
