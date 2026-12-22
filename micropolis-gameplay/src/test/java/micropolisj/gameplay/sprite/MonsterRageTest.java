package micropolisj.gameplay.sprite;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** What a monster does once it reached the worst pollution. */
class MonsterRageTest {
  /** Where a monster made at tile 50, 50 appears and returns to. */
  private static final List<Object> HOME = List.of(50 * 16 + 96, 50 * 16 + 24);

  /** Where a monster heads after it arrived at its target with {@code count} steps left. */
  private static List<Object> nextTarget(int count, boolean purposeful) {
    CityParts parts = TownFixture.flatParts(1);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.PURPOSEFUL_MONSTER, purposeful);
    MonsterSprite monster = new MonsterSprite(parts, 50, 50);
    monster.setX(960);
    monster.setY(800);
    monster.setDestX(960);
    monster.setDestY(800);
    monster.setCount(count);
    monster.move();
    return List.of(monster.getDestX(), monster.getDestY());
  }

  @Test
  void picksAnotherTargetWhileItRages() {
    assertThat(nextTarget(1000, /* purposeful= */ true)).isNotEqualTo(HOME);
  }

  @Test
  void goesHomeWhenItsRageIsOver() {
    assertThat(nextTarget(0, /* purposeful= */ true)).isEqualTo(HOME);
  }

  @Test
  void goesHomeAtOnceWithoutTheRule() {
    assertThat(nextTarget(1000, /* purposeful= */ false)).isEqualTo(HOME);
  }
}
