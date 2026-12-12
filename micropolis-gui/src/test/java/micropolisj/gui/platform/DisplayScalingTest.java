package micropolisj.gui.platform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DisplayScalingTest {

  private final FakeDisplay display = new FakeDisplay();

  @Test
  void aChosenScaleIsApplied() {
    assertThat(display.applied(150)).contains("1.5");
  }

  @Test
  void aScaleGivenOnTheCommandLineWins() {
    display.getProperties().put(FakeDisplay.SCALE_PROPERTY, "3");

    assertThat(display.applied(150)).contains("3");
  }

  @Test
  void automaticLeavesOtherSystemsToTheirOwnScaling() {
    display.getProperties().put("os.name", "Windows 11");
    display.screens(FakeDisplay.FOUR_K);

    assertThat(display.applied(UiScale.AUTOMATIC)).isEmpty();
  }

  @Test
  void automaticRespectsGdkScale() {
    display.getEnvironment().put("GDK_SCALE", "2");
    display.screens(FakeDisplay.FOUR_K);

    assertThat(display.applied(UiScale.AUTOMATIC)).isEmpty();
  }
}
