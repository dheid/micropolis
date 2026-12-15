package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class ScenarioVerdictTest {

  private final List<Speed> speeds = new ArrayList<>();
  private final List<String> asked = new ArrayList<>();
  private final ScenarioVerdict verdict =
      new ScenarioVerdict(speeds::add, () -> asked.add("what to play?"));

  @Test
  void stopsTheCityWhenTheScenarioIsLost() {
    verdict.received(MicropolisMessage.SCENARIO_LOST);

    assertThat(speeds).containsExactly(Speed.PAUSED);
  }

  @Test
  void asksWhatToPlayWhenTheScenarioIsLost() {
    verdict.received(MicropolisMessage.SCENARIO_LOST);

    assertThat(asked).containsExactly("what to play?");
  }

  @Test
  void leavesTheCityToThePlayerWhenTheScenarioIsWon() {
    verdict.received(MicropolisMessage.SCENARIO_WON);

    assertThat(speeds).isEmpty();
  }

  @Test
  void asksNothingWhenTheScenarioIsWon() {
    verdict.received(MicropolisMessage.SCENARIO_WON);

    assertThat(asked).isEmpty();
  }

  @Test
  void ignoresTheOtherMessagesOfTheCity() {
    verdict.received(MicropolisMessage.HIGH_CRIME);

    assertThat(asked).isEmpty();
  }
}
