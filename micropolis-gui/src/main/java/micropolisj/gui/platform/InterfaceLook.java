package micropolisj.gui.platform;

import static com.google.common.base.Preconditions.checkState;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatSystemProperties;
import java.awt.Font;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * The look of the controls around the map. The game, the tests and the pictures of the playtest
 * install it here, so that all of them show what players see.
 */
public final class InterfaceLook {
  /** The size of the texts of Swing's default look, which the windows are laid out for. */
  private static final float TEXT_SIZE = 12;

  private InterfaceLook() {}

  /**
   * Installs FlatLaf's neutral light theme; call it on the UI thread before the first component.
   */
  public static void install() {
    // "Interface Size" is the only scaling; FlatLaf would scale a second time on Linux
    System.setProperty(FlatSystemProperties.UI_SCALE_ENABLED, "false");
    if (!(UIManager.getLookAndFeel() instanceof FlatLaf)) {
      checkState(FlatLightLaf.setup(), "FlatLaf cannot be installed");
      Font text = UIManager.getFont("defaultFont").deriveFont(TEXT_SIZE);
      UIManager.put("defaultFont", new FontUIResource(text));
    }
  }
}
