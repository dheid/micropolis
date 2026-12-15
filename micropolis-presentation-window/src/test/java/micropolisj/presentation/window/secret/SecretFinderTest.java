package micropolisj.presentation.window.secret;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import micropolisj.presentation.client.secret.Secret;
import org.junit.jupiter.api.Test;

class SecretFinderTest {
  private final List<Secret> found = new ArrayList<>();
  private final SecretFinder finder = new SecretFinder(found::add);

  private void type(String text, Component source) {
    text.chars()
        .forEach(c ->
            finder.dispatchKeyEvent(
                new KeyEvent(source, KeyEvent.KEY_TYPED, 0, 0, KeyEvent.VK_UNDEFINED, (char) c)));
  }

  private void query(int times) {
    IntStream.range(0, times).forEach(i -> finder.queried(3, 4));
  }

  @Test
  void findsTheWordOfTheTreasury() {
    type("xxFuNd", new JPanel());

    assertThat(found).containsExactly(Secret.FUND_WORD);
  }

  @Test
  void ignoresTheWordTypedIntoATextField() {
    type("fund", new JTextField());

    assertThat(found).isEmpty();
  }

  @Test
  void findsTheWordWhileTheTickerHasTheFocus() {
    JTextPane ticker = new JTextPane();
    ticker.setEditable(false);

    type("fund", ticker);

    assertThat(found).containsExactly(Secret.FUND_WORD);
  }

  @Test
  void leavesTypedKeysToTheGame() {
    KeyEvent event =
        new KeyEvent(new JPanel(), KeyEvent.KEY_TYPED, 0, 0, KeyEvent.VK_UNDEFINED, 'f');

    assertThat(finder.dispatchKeyEvent(event)).isFalse();
  }

  @Test
  void noticesTheSamePlaceAskedSevenTimes() {
    query(7);

    assertThat(found).containsExactly(Secret.STARED_AT_LOT);
  }

  @Test
  void overlooksTheSamePlaceAskedSixTimes() {
    query(6);

    assertThat(found).isEmpty();
  }

  @Test
  void startsCountingAgainAfterAskingElsewhere() {
    query(6);
    finder.queried(5, 4);
    query(1);

    assertThat(found).isEmpty();
  }
}
