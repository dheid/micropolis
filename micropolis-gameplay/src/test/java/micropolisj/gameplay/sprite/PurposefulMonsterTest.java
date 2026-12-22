package micropolisj.gameplay.sprite;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class PurposefulMonsterTest {
  private static final int NORTH_EAST = 0;
  private static final int SOUTH_EAST = 1;
  private static final int SOUTH_WEST = 2;
  private static final int NORTH_WEST = 3;
  private static final int[] TARGET_X = {500, 500, -500, -500};
  private static final int[] TARGET_Y = {-500, 500, 500, -500};
  private static final int SEEDS = 200;

  private static CityParts city(long seed, boolean purposeful) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.PURPOSEFUL_MONSTER, purposeful);
    return parts;
  }

  /** A monster in the middle of the map, walking one heading with its target in another. */
  private static MonsterSprite monster(CityParts parts, int heading, int target) {
    MonsterSprite monster = new MonsterSprite(parts, 50, 50);
    monster.setX(960);
    monster.setY(800);
    monster.setDestX(960 + TARGET_X[target]);
    monster.setDestY(800 + TARGET_Y[target]);
    monster.setFrame(heading * 3 + 2);
    return monster;
  }

  /** Every frame group seen until the monster walks towards its target. */
  private static Set<String> seenUntilFacing(int heading, int target) {
    String[] walking = {"NE", "SE", "SW", "NW"};
    String[] turning = {"N", "E", "S", "W"};
    Set<String> seen = new TreeSet<>();
    for (int seed = 0; seed < SEEDS; seed++) {
      MonsterSprite monster = monster(city(seed, /* purposeful= */ true), heading, target);
      for (int i = 0; i < 300 && (monster.getFrame() - 1) / 3 != target; i++) {
        monster.move();
        int frame = monster.getFrame();
        seen.add(frame > 12 ? turning[frame - 13] : walking[(frame - 1) / 3]);
      }
    }
    return seen;
  }

  private static int stepsToArrive(boolean purposeful) {
    return IntStream.range(0, SEEDS)
        .map(seed -> {
          MonsterSprite monster = monster(city(seed, purposeful), SOUTH_WEST, NORTH_EAST);
          int steps = 0;
          while (steps < 2000 && monster.getDestX() == 960 + TARGET_X[NORTH_EAST]) {
            monster.move();
            steps++;
          }
          return steps;
        })
        .sum();
  }

  @Test
  void turnsLeftWhenThatIsShorter() {
    assertThat(seenUntilFacing(SOUTH_EAST, NORTH_EAST)).containsOnly("SE", "E", "NE");
  }

  @Test
  void turnsRightWhenThatIsShorter() {
    assertThat(seenUntilFacing(NORTH_WEST, NORTH_EAST)).containsOnly("NW", "N", "NE");
  }

  @Test
  void keepsFacingWestWhileItTurnsFromNorthWestToSouthWest() {
    assertThat(seenUntilFacing(NORTH_WEST, SOUTH_WEST)).containsOnly("NW", "W", "SW");
  }

  @Test
  void turnsAroundByEitherSide() {
    assertThat(seenUntilFacing(SOUTH_WEST, NORTH_EAST)).contains("SE", "NW");
  }

  @Test
  void reachesItsTargetSooner() {
    assertThat(stepsToArrive(/* purposeful= */ true))
        .isLessThan(stepsToArrive(/* purposeful= */ false));
  }

  @Test
  void walksAsBeforeWithoutTheRule() {
    MonsterSprite monster = monster(city(7, /* purposeful= */ false), SOUTH_WEST, NORTH_EAST);
    List<String> path = new ArrayList<>();

    for (int i = 1; i <= 200; i++) {
      monster.move();
      if (i % 10 == 0) {
        path.add(monster.getX() + "," + monster.getY() + "," + monster.getFrame());
      }
    }

    assertThat(path)
        .containsExactly(
            "940,820,8",
            "924,832,11",
            "924,832,13",
            "904,812,10",
            "884,792,12",
            "864,772,10",
            "850,758,11",
            "844,752,11",
            "824,732,11",
            "806,714,16",
            "810,710,3",
            "830,690,1",
            "850,670,3",
            "870,650,1",
            "890,630,3",
            "910,610,1",
            "930,590,3",
            "950,570,1",
            "970,550,3",
            "990,530,1");
  }
}
