package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The horn of a jam, heard for ten minutes. */
class JamHornTest {
  private static final int TEN_MINUTES = 600;
  private static final int LIGHT_TRAFFIC = 80;
  private static final int DENSE_TRAFFIC = 144;
  private static final int COLUMN = 20;
  private static final String HORN = "horn";

  private final AmbienceStage stage = new AmbienceStage();

  private List<String> singles() {
    stage.begin();
    stage.pass(TEN_MINUTES);
    return stage.getOutput().getSingles();
  }

  @Test
  void honksAtAJammedCrossing() {
    stage.getCity().buildEverywhere(DENSE_TRAFFIC);

    assertThat(singles()).contains(HORN);
  }

  @Test
  void neverHonksOnAJammedRoadWithoutACrossing() {
    stage.getCity().build(DENSE_TRAFFIC, COLUMN, COLUMN + 1);

    assertThat(singles()).doesNotContain(HORN);
  }

  @Test
  void neverHonksInLightTraffic() {
    stage.getCity().buildEverywhere(LIGHT_TRAFFIC);

    assertThat(singles()).doesNotContain(HORN);
  }

  @Test
  void leavesAtLeastTwentySecondsBetweenTwoHorns() {
    stage.getCity().buildEverywhere(DENSE_TRAFFIC);
    stage.begin();

    List<Integer> starts = new ArrayList<>();
    for (int millis = 0; millis < TEN_MINUTES * 1000; millis += Ambience.LOOK_MILLIS) {
      int before = stage.getOutput().getSingles().size();
      stage.getScheduler().elapse();
      List<String> heard = stage.getOutput().getSingles();
      if (heard.subList(before, heard.size()).contains(HORN)) {
        starts.add(millis);
      }
    }

    assertThat(starts)
        .hasSizeGreaterThan(4)
        .isSorted()
        .allSatisfy(start ->
            assertThat(starts.stream().filter(other -> other < start && start - other < 20_000))
                .isEmpty());
  }
}
