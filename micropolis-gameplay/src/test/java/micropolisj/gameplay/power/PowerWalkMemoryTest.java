package micropolisj.gameplay.power;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** Which walk repeats the one before, by its capacity and its plants. */
class PowerWalkMemoryTest {
  private static final int CAPACITY = 700;
  private static final CityLocation FIRST = new CityLocation(10, 10);
  private static final CityLocation SECOND = new CityLocation(30, 30);

  private final CityParts parts = TownFixture.flatParts(1);
  private final PowerWalkMemory memory = new PowerWalkMemory(parts.getMap(), parts.getSettings());

  private void walked(boolean sufficed) {
    memory.record(CAPACITY, List.of(FIRST, SECOND));
    memory.setSufficed(sufficed);
  }

  @Test
  void repeatsAWalkWithTheSameCapacityAndPlants() {
    walked(/* sufficed= */ true);

    assertThat(memory.isRepeat(CAPACITY, List.of(FIRST, SECOND))).isTrue();
  }

  @Test
  void repeatsNothingBeforeTheFirstWalk() {
    assertThat(memory.isRepeat(0, List.of())).isFalse();
  }

  @Test
  void repeatsNoWalkThatRanOutOfPower() {
    walked(/* sufficed= */ false);

    assertThat(memory.isRepeat(CAPACITY, List.of(FIRST, SECOND))).isFalse();
  }

  @Test
  void repeatsNoForgottenWalk() {
    walked(/* sufficed= */ true);
    memory.forget();

    assertThat(memory.isRepeat(CAPACITY, List.of(FIRST, SECOND))).isFalse();
  }

  @Test
  void walksAgainForAnotherCapacity() {
    walked(/* sufficed= */ true);

    assertThat(memory.isRepeat(CAPACITY + 1, List.of(FIRST, SECOND))).isFalse();
  }

  @Test
  void walksAgainForAnAddedPlant() {
    walked(/* sufficed= */ true);

    assertThat(memory.isRepeat(CAPACITY, List.of(FIRST, SECOND, new CityLocation(5, 5)))).isFalse();
  }

  @Test
  void walksAgainForARemovedPlant() {
    walked(/* sufficed= */ true);

    assertThat(memory.isRepeat(CAPACITY, List.of(FIRST))).isFalse();
  }

  @Test
  void walksAgainForAnotherOrderOfThePlants() {
    walked(/* sufficed= */ true);

    assertThat(memory.isRepeat(CAPACITY, List.of(SECOND, FIRST))).isFalse();
  }
}
