package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.gameplay.run.RunStart;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the player removed stays removed while the same city goes on. */
class ScoreKeeperRemovalTest {

  @TempDir private Path folder;

  @Test
  void doesNotEnterARemovedResultAgainAtTheNextEvaluation() {
    FakeRunCity city = new FakeRunCity(folder).playing(RunStart.NEW_MAP, 9).followed();
    city.closeYears(10);
    city.getScores()
        .remove(city.entries(ScoreCategory.AFTER_10_YEARS, "", /* aided= */ false).getFirst());

    city.closeYears(11);

    assertThat(city.entries(ScoreCategory.AFTER_10_YEARS, "", /* aided= */ false)).isEmpty();
  }
}
