package micropolisj.presentation.views.panel;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.AbstractButton;

/**
 * For buttons that are nothing but their icon: no outline around the icon, but the focus ring of
 * the theme while they have the keyboard focus.
 */
final class FocusRing {
  private static final String STYLE = "borderWidth: 0; focusWidth: 2; innerFocusWidth: 0";

  private FocusRing() {}

  static void only(AbstractButton button) {
    button.putClientProperty(FlatClientProperties.STYLE, STYLE);
  }
}
