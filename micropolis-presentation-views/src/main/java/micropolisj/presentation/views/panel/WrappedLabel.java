package micropolisj.presentation.views.panel;

import com.google.common.html.HtmlEscapers;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.function.IntSupplier;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;
import micropolisj.subsystem.platform.Spacing;
import org.jspecify.annotations.Nullable;

/**
 * A text that breaks into lines no wider than a given width, so that a long translation does not
 * widen the narrow panel around it.
 */
final class WrappedLabel extends JLabel {
  private static final long serialVersionUID = 1L;

  /** The widest line in pixels, enlarged with the interface already. */
  private final transient IntSupplier widest;

  /** The text as the label measured it last; the label makes a new one for each text and font. */
  private transient @Nullable View measured;

  /** The width of the measured text in one line. */
  private float unwrapped;

  /**
   * @param markup the HTML of the text, without the {@code html} element
   * @param widest the widest line in pixels, before enlarging with the interface
   */
  WrappedLabel(String markup, int widest) {
    this(markup, () -> Spacing.length(widest));
  }

  /**
   * @param markup the HTML of the text, without the {@code html} element
   * @param widest the widest line in pixels at the time of asking, as for a text as wide as a panel
   *     that the player resizes
   */
  WrappedLabel(String markup, IntSupplier widest) {
    super("<html>" + markup + "</html>");
    this.widest = widest;
  }

  /** A plain text, which may hold characters that HTML reserves. */
  static WrappedLabel plain(String text, int widest) {
    return new WrappedLabel(HtmlEscapers.htmlEscaper().escape(text), widest);
  }

  /** A plain text whose widest line is known only at the time of asking. */
  static WrappedLabel plain(String text, IntSupplier widest) {
    return new WrappedLabel(HtmlEscapers.htmlEscaper().escape(text), widest);
  }

  // a label asks its text for one line; the lines of the wrapped text decide the height
  @Override
  public Dimension getPreferredSize() {
    View text = text();
    float width = Math.min(unwrappedWidth(text), widest.getAsInt());
    text.setSize(width, 0);
    float height = text.getPreferredSpan(View.Y_AXIS);
    Insets insets = getInsets();
    return new Dimension(
        (int) Math.ceil(width) + insets.left + insets.right,
        (int) Math.ceil(height) + insets.top + insets.bottom);
  }

  // the label paints the text as wide as its lines were last wrapped, so they follow the bounds
  @Override
  public void setBounds(int x, int y, int width, int height) {
    boolean resized = width != getWidth();
    super.setBounds(x, y, width, height);
    if (resized) {
      Insets insets = getInsets();
      View text = text();
      unwrappedWidth(text);
      text.setSize(Math.max(0, width - insets.left - insets.right), 0);
      revalidate();
    }
  }

  // once wrapped, a text wants the width it was wrapped at, so it is measured before that
  private float unwrappedWidth(View text) {
    if (!text.equals(measured)) {
      unwrapped = text.getPreferredSpan(View.X_AXIS);
      measured = text;
    }
    return unwrapped;
  }

  private View text() {
    return (View) getClientProperty(BasicHTML.propertyKey);
  }
}
