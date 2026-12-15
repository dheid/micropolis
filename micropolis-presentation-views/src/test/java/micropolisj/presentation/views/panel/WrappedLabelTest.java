package micropolisj.presentation.views.panel;

import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatClientProperties;
import org.junit.jupiter.api.Test;

class WrappedLabelTest {
  private static final String TEXT = "Public Opinion";

  @Test
  void namesThePlainTextForScreenReaders() {
    WrappedLabel label = WrappedLabel.plain("Jobs & Taxes", 100);

    assertThat(label.getAccessibleContext().getAccessibleName()).isEqualTo("Jobs & Taxes");
  }

  @Test
  void measuresTheTextInTheFontOfItsStyle() {
    WrappedLabel label = WrappedLabel.plain(TEXT, 1000);

    label.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
    label.updateUI();

    assertThat(label.getPreferredSize().width)
        .isGreaterThanOrEqualTo(label.getFontMetrics(label.getFont()).stringWidth(TEXT));
  }
}
