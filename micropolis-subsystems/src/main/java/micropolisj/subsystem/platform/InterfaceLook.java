package micropolisj.subsystem.platform;

import static com.google.common.base.Preconditions.checkState;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatSystemProperties;
import com.formdev.flatlaf.util.UIScale;
import java.awt.Font;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import micropolisj.foundation.setting.InterfaceTheme;

/**
 * The look of the controls around the map. The game, the tests and the pictures of the playtest
 * install it here, so that all of them show what players see.
 */
public final class InterfaceLook {
  /** At this size a line of the system font is at least 18 px high (docs/UI_GUIDELINES.md). */
  private static final float TEXT_SIZE = 16;

  private InterfaceLook() {}

  /** Installs the default theme; call it on the UI thread before the first component. */
  public static void install() {
    install(InterfaceTheme.LIGHT);
  }

  /** Installs a theme; call it on the UI thread before the first component. */
  public static void install(InterfaceTheme theme) {
    // "Interface Size" is the only scaling; FlatLaf would add its own guess from the font on Linux
    System.setProperty(FlatSystemProperties.UI_SCALE_ENABLED, "false");
    FlatLaf lookAndFeel = ThemeLooks.create(theme);
    if (!lookAndFeel.getClass().isInstance(UIManager.getLookAndFeel())) {
      // the text font of an earlier theme would be taken as the base of the next one
      UIManager.put("defaultFont", null);
      checkState(FlatLaf.setup(lookAndFeel), "FlatLaf cannot be installed");
      Font text = UIManager.getFont("defaultFont").deriveFont(TEXT_SIZE * UIScale.getZoomFactor());
      UIManager.put("defaultFont", new FontUIResource(text));
    }
  }

  /**
   * Enlarges text, controls and {@link Spacing} by the factor, on top of what Java2D does. Call it
   * on the UI thread after {@link #install} and before the first component.
   */
  public static void zoom(float factor) {
    UIScale.setZoomFactor(factor);
  }

  /**
   * The factor set by {@link #zoom}, for parts that are not drawn by Swing, such as composables.
   */
  public static float zoomFactor() {
    return UIScale.getZoomFactor();
  }

  /** Switches the animations of the look and feel off, or back on. */
  public static void reduceMotion(boolean reduced) {
    // FlatLaf asks this property before every animation
    System.setProperty(FlatSystemProperties.ANIMATION, Boolean.toString(!reduced));
  }

  /** Switches the theme of all open windows. */
  public static void apply(InterfaceTheme theme) {
    install(theme);
    FlatLaf.updateUI();
  }
}
