package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class RunAidTest {

  @Test
  void filesKeepTheNumberOfEachAid() {
    assertThat(Arrays.stream(RunAid.values()).map(aid -> aid + " " + aid.getNumber()))
        .containsExactly(
            "FUNDS_KEYWORD 0", "WENT_BACK 1", "EASIER_LEVEL 2", "CHANGED_RULES 3", "MODS 4");
  }
}
