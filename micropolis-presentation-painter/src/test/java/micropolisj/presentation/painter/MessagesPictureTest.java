package micropolisj.presentation.painter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;
import micropolisj.presentation.client.notification.MessageLog;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class MessagesPictureTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void showsRepeatedLineWithItsCount() {
    MessageLog log = new MessageLog();
    log.append("A");
    log.append("A");
    assertThat(labelTexts(MessagesPicture.create(log))).containsExactly("A (x2)");
  }

  @Test
  void showsSingleLineWithoutCount() {
    MessageLog log = new MessageLog();
    log.append("A");
    assertThat(labelTexts(MessagesPicture.create(log))).containsExactly("A");
  }

  private static List<String> labelTexts(JPanel panel) {
    return Arrays.stream(panel.getComponents()).map(c -> ((JLabel) c).getText()).toList();
  }
}
