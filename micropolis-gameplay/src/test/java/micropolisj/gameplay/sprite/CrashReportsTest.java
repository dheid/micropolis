package micropolisj.gameplay.sprite;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrashReportsTest {

  @ParameterizedTest
  @CsvSource({
    "AIR, PLANECRASH_REPORT",
    "SHI, SHIPWRECK_REPORT",
    "TRA, TRAIN_CRASH_REPORT",
    "BUS, TRAIN_CRASH_REPORT",
    "COP, COPTER_CRASH_REPORT"
  })
  void vehiclesReportTheirCrash(SpriteKind kind, MicropolisMessage message) {
    assertThat(CrashReports.reportFor(kind)).contains(message);
  }

  @ParameterizedTest
  @CsvSource({"GOD", "TOR", "EXP"})
  void otherSpritesCrashSilently(SpriteKind kind) {
    assertThat(CrashReports.reportFor(kind)).isEmpty();
  }
}
