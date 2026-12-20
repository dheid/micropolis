package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class FireworkShowTest {
  private final FireworkShow show = FireworkShow.randomFrom(new Random(7));

  @ParameterizedTest
  @EnumSource(
      names = {
        "POP_2K_REACHED",
        "POP_10K_REACHED",
        "POP_50K_REACHED",
        "POP_100K_REACHED",
        "POP_500K_REACHED"
      })
  void celebratesEveryPopulationMilestone(MicropolisMessage message) {
    assertThat(FireworkShow.celebrates(message)).isTrue();
  }

  @Test
  void celebratesNoFire() {
    assertThat(FireworkShow.celebrates(MicropolisMessage.FIRE_REPORT)).isFalse();
  }

  @Test
  void burstsSevenTimesOneEveryGap() {
    assertThat(show.getBursts())
        .extracting(FireworkBurst::startMillis)
        .containsExactly(0, 450, 900, 1350, 1800, 2250, 2700);
  }

  @Test
  void burstsOnlyInTheUpperMiddleOfTheView() {
    assertThat(show.getBursts())
        .allSatisfy(burst -> {
          assertThat(burst.x()).isBetween(0.15f, 0.85f);
          assertThat(burst.y()).isBetween(0.15f, 0.55f);
        });
  }

  @Test
  void takesTheColorsInTurn() {
    assertThat(show.getBursts())
        .extracting(FireworkBurst::argb)
        .containsExactly(
            0xFFFFD27A, 0xFFFF6B5E, 0xFF7CFF9B, 0xFF7AB8FF, 0xFFE08CFF, 0xFFFFD27A, 0xFFFF6B5E);
  }

  @Test
  void isTheSameForGeneratorsWithTheSameSeed() {
    assertThat(FireworkShow.randomFrom(new Random(7)).getBursts())
        .isNotEmpty()
        .isEqualTo(show.getBursts());
  }

  @Test
  void hasNoAgeBeforeABurstStarts() {
    assertThat(show.getBursts().get(1).ageAt(449)).isEqualTo(-1f);
  }

  @Test
  void startsAtAgeZero() {
    assertThat(show.getBursts().get(1).ageAt(450)).isZero();
  }

  @Test
  void agesWithTheShareOfItsLife() {
    assertThat(show.getBursts().get(1).ageAt(1150)).isEqualTo(0.5f);
  }

  @Test
  void hasNoAgeAfterABurstEnded() {
    assertThat(show.getBursts().get(1).ageAt(1851)).isEqualTo(-1f);
  }

  @Test
  void runsUntilTheLastBurstEnds() {
    assertThat(show.isOver(4100)).isFalse();
  }

  @Test
  void isOverAfterTheLastBurst() {
    assertThat(show.isOver(4101)).isTrue();
  }
}
