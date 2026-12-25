package micropolisj.gameplay.move;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class PlayerMoveTest {

  @Test
  void aReloadKeepsTheSha256OfTheCityFile() {
    byte[] file = "abc".getBytes(StandardCharsets.US_ASCII);

    assertThat(ReloadMove.opening(1, file).citySha256())
        .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
  }

  @Test
  void theRulesOfAnOptionsMoveDoNotFollowTheSetItWasMadeFrom() {
    Set<CityRule> rules = EnumSet.of(CityRule.WIDE_ROADS);
    OptionsMove move =
        new OptionsMove(
            /* autoBulldoze= */ true,
            /* autoBudget= */ false,
            /* autoGo= */ false,
            Speed.NORMAL,
            /* noDisasters= */ true,
            0,
            GameMode.MODERN,
            rules);

    rules.add(CityRule.WIND_POWER);

    assertThat(move.rules()).containsExactly(CityRule.WIDE_ROADS);
  }
}
