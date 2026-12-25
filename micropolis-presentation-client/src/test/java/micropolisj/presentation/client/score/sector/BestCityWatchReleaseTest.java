package micropolisj.presentation.client.score.sector;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.bestcity.BestCityRow;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class BestCityWatchReleaseTest {

  private final LocalScores scores = new LocalScores();
  private final BestCityWatch watch =
      new BestCityWatch(task -> task.accept(scores), new MessageLog(), new BestCityRow());

  @Test
  void letsGoOfTheCityBefore() {
    ReleaseProbe replaced = followCityThenAnother();

    assertThat(replaced.isReleased()).isTrue();
  }

  private ReleaseProbe followCityThenAnother() {
    FakeCityEvents before = new FakeCityEvents();
    watch.accept(before.watched());
    watch.accept(new FakeCityEvents().watched());
    return new ReleaseProbe(before);
  }
}
