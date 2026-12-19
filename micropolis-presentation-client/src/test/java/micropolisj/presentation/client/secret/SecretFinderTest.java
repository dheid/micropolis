package micropolisj.presentation.client.secret;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class SecretFinderTest {
  private final List<Secret> found = new ArrayList<>();
  private final AtomicInteger fundWords = new AtomicInteger();
  private final SecretFinder finder = new SecretFinder(found::add, fundWords::incrementAndGet);

  private void type(String text) {
    text.chars().forEach(c -> finder.typed((char) c));
  }

  private void query(int times) {
    IntStream.range(0, times).forEach(i -> finder.queried(3, 4));
  }

  @Test
  void findsTheWordOfTheTreasury() {
    type("xxFuNd");

    assertThat(found).containsExactly(Secret.FUND_WORD);
  }

  @Test
  void overlooksAnInterruptedWord() {
    type("fun d");

    assertThat(found).isEmpty();
  }

  @Test
  void findsTheWordAgainAfterItWasFound() {
    type("fundfund");

    assertThat(found).hasSize(2);
  }

  @Test
  void callsTheTreasuryEveryTimeTheWordIsTyped() {
    type("fundfund");

    assertThat(fundWords).hasValue(2);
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
