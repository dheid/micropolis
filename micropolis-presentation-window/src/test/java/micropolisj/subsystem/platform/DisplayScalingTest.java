package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.setting.UiScale;
import org.junit.jupiter.api.Test;

class DisplayScalingTest {

  private final FakeDisplay display = new FakeDisplay();

  @Test
  void aChosenScaleIsApplied() {
    assertThat(display.applied(250)).contains("2.0");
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

  @Test
  void theLookAndFeelEnlargesWhatJava2dLeavesOfAChosenScale() {
    assertThat(display.zoom(150)).isEqualTo(1.5f);
  }

  @Test
  void theLookAndFeelAddsNothingToAScaleFromTheCommandLine() {
    display.getProperties().put(FakeDisplay.SCALE_PROPERTY, "3");

    assertThat(display.zoom(150)).isEqualTo(1f);
  }

  @Test
  void theLookAndFeelAddsNothingToAnAutomaticScale() {
    display.screens(FakeDisplay.FOUR_K);

    assertThat(display.zoom(UiScale.AUTOMATIC)).isEqualTo(1f);
  }

  @Test
  void macOsIsNotToldAScaleAsItIgnoresIt() {
    display.getProperties().put("os.name", "Mac OS X");

    assertThat(display.applied(150)).isEmpty();
  }

  @Test
  void onMacOsTheLookAndFeelDoesAllTheEnlarging() {
    display.getProperties().put("os.name", "Mac OS X");

    assertThat(display.zoom(250)).isEqualTo(2.5f);
  }
}
