package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The indicator of the status bar for the next city class. */
class StatusBarProgressTest {
  private final StatusBarModel status = new StatusBarModel();

  @Test
  void isSwitchedOffAtFirst() {
    status.showCensus(new FixedCityTime(0), 5000);

    assertThat(status.getProgress()).isEmpty();
  }

  @Test
  void showsTheProgressWhenSwitchedOn() {
    status.showCensus(new FixedCityTime(0), 5000);
    status.showCityClassProgress(true);

    assertThat(status.getProgress()).isPresent();
  }

  @Test
  void showsNothingBeforeTheFirstCensus() {
    status.showCityClassProgress(true);

    assertThat(status.getProgress()).isEmpty();
  }
}
