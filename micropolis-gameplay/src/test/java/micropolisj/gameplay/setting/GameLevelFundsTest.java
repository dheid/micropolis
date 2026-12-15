package micropolisj.gameplay.setting;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class GameLevelFundsTest {

  @Test
  void rejectsStartingFundsForAnUnknownLevel() {
    assertThatThrownBy(() -> GameLevel.getStartingFunds(GameLevel.MAX_LEVEL + 1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
