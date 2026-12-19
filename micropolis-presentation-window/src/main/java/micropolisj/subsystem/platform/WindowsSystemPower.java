package micropolisj.subsystem.platform;

import com.sun.jna.Function;
import java.util.Arrays;
import java.util.function.Supplier;

/** Calls {@code GetSystemPowerStatus} of Windows. */
final class WindowsSystemPower implements Supplier<byte[]> {
  private static final System.Logger LOG = System.getLogger(WindowsSystemPower.class.getName());

  /** Size of the structure {@code SYSTEM_POWER_STATUS}. */
  private static final int SIZE = 12;

  private static final byte UNKNOWN = -1;

  @Override
  public byte[] get() {
    byte[] status = new byte[SIZE];
    try {
      Function call = Function.getFunction("kernel32", "GetSystemPowerStatus");
      if (call.invokeInt(new Object[] {status}) != 0) {
        return status;
      }
    } catch (LinkageError e) {
      // without the native part of JNA, for example if the temporary folder forbids programs
      LOG.log(System.Logger.Level.DEBUG, "Cannot ask Windows for the power status", e);
    }
    Arrays.fill(status, UNKNOWN);
    return status;
  }
}
