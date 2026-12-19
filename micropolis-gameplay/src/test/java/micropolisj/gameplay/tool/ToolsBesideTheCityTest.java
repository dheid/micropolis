package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ToolsBesideTheCityTest {

  @Test
  void onlyTheQueryAndTheChalkToolsLeaveTheCityAlone() {
    assertThat(Arrays.stream(MicropolisTool.values()).filter(tool -> !tool.changesCity()))
        .containsExactly(MicropolisTool.QUERY, MicropolisTool.CHALK, MicropolisTool.ERASER);
  }
}
