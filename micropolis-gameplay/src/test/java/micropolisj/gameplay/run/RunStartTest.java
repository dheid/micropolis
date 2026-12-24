package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class RunStartTest {

  @Test
  void theNumbersOfFilesStayAsTheyAre() {
    assertThat(Arrays.stream(RunStart.values()).map(start -> start + "=" + start.getNumber()))
        .containsExactly("NEW_MAP=0", "SCENARIO=1", "WEEKLY=2", "CHALLENGE=3");
  }
}
