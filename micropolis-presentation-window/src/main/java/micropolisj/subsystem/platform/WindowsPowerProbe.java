package micropolisj.subsystem.platform;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.power.PowerState;

/** Reads the structure {@code SYSTEM_POWER_STATUS} that Windows fills. */
@RequiredArgsConstructor
final class WindowsPowerProbe implements Supplier<PowerState> {
  private static final int LINE_STATUS = 0;
  private static final int LINE_OFFLINE = 0;
  private static final int SAVER_STATUS = 3;
  private static final int SAVER_ON = 1;

  private final Supplier<byte[]> systemPowerStatus;

  @Override
  public PowerState get() {
    byte[] status = systemPowerStatus.get();
    return new PowerState(status[LINE_STATUS] == LINE_OFFLINE, status[SAVER_STATUS] == SAVER_ON);
  }
}
