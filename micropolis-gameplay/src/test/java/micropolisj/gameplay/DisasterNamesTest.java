package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DisasterNamesTest {

  @Test
  void offersTheDisastersInTheOrderOfTheClassicMenu() {
    assertThat(Disaster.values())
        .extracting(Disaster::name)
        .containsExactly(
            "MONSTER", "FIRE", "FLOOD", "MELTDOWN", "TORNADO", "EARTHQUAKE", "AIR_CRASH");
  }
}
