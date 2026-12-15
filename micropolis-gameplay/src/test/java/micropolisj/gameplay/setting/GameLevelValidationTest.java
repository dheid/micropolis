package micropolisj.gameplay.setting;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Random;
import micropolisj.gameplay.City;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

@NullMarked
class GameLevelValidationTest {

  @Test
  void rejectsUnknownGameLevel() {
    City city = new City(new Random(1));

    assertThatThrownBy(() -> city.getSettings().setGameLevel(GameLevel.MAX_LEVEL + 1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
