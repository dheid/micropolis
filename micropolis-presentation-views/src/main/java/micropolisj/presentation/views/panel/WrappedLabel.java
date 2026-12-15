package micropolisj.presentation.views.panel;

import com.google.common.html.HtmlEscapers;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;
import micropolisj.subsystem.platform.Spacing;

/**
 * A text that breaks into lines no wider than a given width, so that a long translation does not
 * widen the narrow panel around it.
 */
final class WrappedLabel extends JLabel {
  private static final long serialVersionUID = 1L;

  /** The widest line in pixels, before enlarging with the interface. */
  private final int widest;

  /**
   * @param markup the HTML of the text, without the {@code html} element
   * @param widest the widest line in pixels, before enlarging with the interface
   */
  WrappedLabel(String markup, int widest) {
    super("<html>" + markup + "</html>");
    this.widest = widest;
  }

  /** A plain text, which may hold characters that HTML reserves. */
  static WrappedLabel plain(String text, int widest) {
    return new WrappedLabel(HtmlEscapers.htmlEscaper().escape(text), widest);
  }

  // a label asks its text for one line; the lines of the wrapped text decide the height
  @Override
  public Dimension getPreferredSize() {
    View text = (View) getClientProperty(BasicHTML.propertyKey);
    float width = Math.min(text.getPreferredSpan(View.X_AXIS), Spacing.length(widest));
    text.setSize(width, 0);
    float height = text.getPreferredSpan(View.Y_AXIS);
    Insets insets = getInsets();
    return new Dimension(
        (int) Math.ceil(width) + insets.left + insets.right,
        (int) Math.ceil(height) + insets.top + insets.bottom);
  }
}
