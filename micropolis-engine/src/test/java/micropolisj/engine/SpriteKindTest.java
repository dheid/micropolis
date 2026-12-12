package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.event.MicropolisMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpriteKindTest {

  @ParameterizedTest
  @CsvSource({
    "AIR, PLANECRASH_REPORT",
    "SHI, SHIPWRECK_REPORT",
    "TRA, TRAIN_CRASH_REPORT",
    "BUS, TRAIN_CRASH_REPORT",
    "COP, COPTER_CRASH_REPORT"
  })
  void vehiclesReportTheirCrash(SpriteKind kind, MicropolisMessage message) {
    assertThat(kind.crashReport()).contains(message);
  }

  @ParameterizedTest
  @CsvSource({"GOD", "TOR", "EXP"})
  void otherSpritesCrashSilently(SpriteKind kind) {
    assertThat(kind.crashReport()).isEmpty();
  }
}
