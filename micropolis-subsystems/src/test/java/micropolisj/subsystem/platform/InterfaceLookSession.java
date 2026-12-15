package micropolisj.subsystem.platform;

import com.google.common.util.concurrent.Uninterruptibles;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javax.swing.SwingUtilities;
import org.jspecify.annotations.Nullable;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

/** Lets every test of this module run under the look and feel of the game. */
public final class InterfaceLookSession implements LauncherSessionListener {

  @Override
  public void launcherSessionOpened(LauncherSession session) {
    FutureTask<@Nullable Void> installation = new FutureTask<>(InterfaceLook::install, null);
    SwingUtilities.invokeLater(installation);
    try {
      Uninterruptibles.getUninterruptibly(installation);
    } catch (ExecutionException e) {
      throw new IllegalStateException("cannot install the look and feel", e);
    }
  }
}
