package micropolisj.subsystem.platform;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

/** The browser the desktop has set up. */
public final class DesktopBrowser implements Browser {
  private static final System.Logger LOG = System.getLogger(DesktopBrowser.class.getName());

  @Override
  public boolean open(URI address) {
    if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
      return false;
    }
    try {
      Desktop.getDesktop().browse(address);
      return true;
    } catch (IOException | SecurityException e) {
      LOG.log(System.Logger.Level.WARNING, "Cannot open " + address, e);
      return false;
    }
  }
}
