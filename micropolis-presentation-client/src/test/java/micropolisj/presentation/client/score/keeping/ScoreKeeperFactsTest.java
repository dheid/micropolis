package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.presentation.client.score.RunFacts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScoreKeeperFactsTest {

  @TempDir private Path folder;

  @Test
  void keepsTheFactsOfTheMomentOfTheResult() {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.NEW_MAP, 9).followed();
    city.useAnAid();

    city.closeYears(10);

    assertThat(city.getEntered().getFirst().entry().facts())
        .extracting(RunFacts::aids)
        .isEqualTo(Set.of(RunAid.WENT_BACK));
  }
}
