package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.power.PowerState;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Every combination of the choice and the power of the device. */
class BatterySaverTest {

  private static PowerState powerNamed(String name) {
    return switch (name) {
      case "MAINS" -> PowerState.MAINS;
      case "BATTERY" -> new PowerState(/* onBattery= */ true, /* powerSaver= */ false);
      case "SAVER_ON_MAINS" -> new PowerState(/* onBattery= */ false, /* powerSaver= */ true);
      case "SAVER_ON_BATTERY" -> new PowerState(/* onBattery= */ true, /* powerSaver= */ true);
      default -> throw new IllegalArgumentException("Unknown power: " + name);
    };
  }

  @ParameterizedTest(name = "{0} with {1} saves: {2}")
  @CsvSource({
    "OFF, MAINS, false",
    "ON_BATTERY, MAINS, false",
    "ALWAYS, MAINS, true",
    "OFF, BATTERY, false",
    "ON_BATTERY, BATTERY, true",
    "ALWAYS, BATTERY, true",
    "OFF, SAVER_ON_MAINS, false",
    "ON_BATTERY, SAVER_ON_MAINS, true",
    "ALWAYS, SAVER_ON_MAINS, true",
    "OFF, SAVER_ON_BATTERY, false",
    "ON_BATTERY, SAVER_ON_BATTERY, true",
    "ALWAYS, SAVER_ON_BATTERY, true"
  })
  void decidesForEveryCombinationOfChoiceAndPower(BatterySaver saver, String power, boolean saves) {
    assertThat(saver.isActiveOn(powerNamed(power))).isEqualTo(saves);
  }
}
