package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Random;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

@NullMarked
class GameLevelValidationTest {

  @Test
  void rejectsUnknownGameLevel() {
    Micropolis city = new Micropolis(new Random(1));

    assertThatThrownBy(() -> city.setGameLevel(GameLevel.MAX_LEVEL + 1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
