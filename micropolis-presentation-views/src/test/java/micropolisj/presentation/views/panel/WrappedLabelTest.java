package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatClientProperties;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;
import org.junit.jupiter.api.Test;

class WrappedLabelTest {
  private static final String TEXT = "Public Opinion";

  /** Long enough to wrap in any of the widths below. */
  private static final String LONG = "<p>" + "word ".repeat(80) + "</p>";

  private static float paintedWidth(JLabel label) {
    return ((View) label.getClientProperty(BasicHTML.propertyKey)).getPreferredSpan(View.X_AXIS);
  }

  @Test
  void claimsNoMoreWidthThanAShortTextNeeds() {
    WrappedLabel label = WrappedLabel.plain(TEXT, 600);

    assertThat(label.getPreferredSize().width)
        .isLessThanOrEqualTo(label.getFontMetrics(label.getFont()).stringWidth(TEXT) + 2);
  }

  @Test
  void wrapsWiderWhenItMayGrowAfterAnEarlierMeasure() {
    AtomicInteger widest = new AtomicInteger(240);
    WrappedLabel label = new WrappedLabel(LONG, widest::get);
    label.getPreferredSize();

    widest.set(600);

    assertThat(label.getPreferredSize().width).isGreaterThan(500);
  }

  @Test
  void wrapsAtTheWidthItIsGiven() {
    WrappedLabel label = new WrappedLabel(LONG, 240);
    label.getPreferredSize();

    label.setBounds(0, 0, 600, 400);

    assertThat(paintedWidth(label)).isGreaterThan(500);
  }

  @Test
  void namesThePlainTextForScreenReaders() {
    WrappedLabel label = WrappedLabel.plain("Jobs & Taxes", 100);

    assertThat(label.getAccessibleContext().getAccessibleName()).isEqualTo("Jobs & Taxes");
  }

  @Test
  void measuresTheTextAgainInTheFontOfANewStyle() {
    WrappedLabel label = WrappedLabel.plain(TEXT, 1000);
    // measured once in the plain font; the HTML text draws in a font that, on macOS, measures
    // narrower than the font of the label, so the label is compared with itself
    int plain = label.getPreferredSize().width;

    label.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
    label.updateUI();

    assertThat(label.getPreferredSize().width).isGreaterThan(plain);
  }
}
