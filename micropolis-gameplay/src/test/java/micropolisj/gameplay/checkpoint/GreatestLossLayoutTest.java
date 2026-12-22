package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.evaluation.ScoreLoss;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** Checkpoints from before the greatest loss of the score was kept. */
class GreatestLossLayoutTest {

  @Test
  void anEarlierCheckpointRestoresACityWithoutGreatestLoss() throws IOException {
    City city = TownFixture.town(7);

    city.getStorage().getCheckpoints().restore(EarlierLayoutsTest.read(StateLayout.EARLIER_VOTES));

    assertThat(city.getEvaluation().getGreatestLoss()).isEqualTo(ScoreLoss.NONE);
  }
}
