package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DeviceLineTest {

  @Test
  void restsTheLineOnceHoweverOftenTheMusicIsChangedWhileHeld() {
    try (FakeMusicDevice device = FakeMusicDevice.working();
        DeviceLine line = new DeviceLine(device)) {
      line.open();
      line.write(new float[2]);
      line.halt();
      line.halt();

      assertThat(device.getHalted().availablePermits()).isEqualTo(1);
    }
  }
}
