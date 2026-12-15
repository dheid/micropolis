package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class PauseResumeTest {
  private final GameFixture game = new GameFixture();

  @Test
  void choosingThePauseAgainResumesAtTheEarlierSpeed() {
    game.getActions().setSpeed(Speed.FAST);
    game.getActions().chooseSpeed(Speed.PAUSED);
    game.getActions().chooseSpeed(Speed.PAUSED);

    assertThat(game.city().getSettings().getOptions().simSpeed()).isEqualTo(Speed.FAST);
  }
}
