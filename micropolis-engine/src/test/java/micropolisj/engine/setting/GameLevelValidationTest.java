package micropolisj.engine.setting;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Random;
import micropolisj.engine.Micropolis;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

@NullMarked
class GameLevelValidationTest {

  @Test
  void rejectsUnknownGameLevel() {
    Micropolis city = new Micropolis(new Random(1));

    assertThatThrownBy(() -> city.getSettings().setGameLevel(GameLevel.MAX_LEVEL + 1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
