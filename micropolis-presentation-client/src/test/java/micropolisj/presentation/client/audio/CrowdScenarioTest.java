package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrowdScenarioTest {
  private final CrowdFixture fixture = new CrowdFixture();

  @ParameterizedTest
  @CsvSource({"SCENARIO_WON, crowd-cheer-small", "SCENARIO_LOST, crowd-grumble-small"})
  void answersTheEndOfAScenario(MicropolisMessage message, String sound) {
    fixture.getCrowd().received(message);

    assertThat(fixture.played()).containsExactly(sound);
  }

  @Test
  void isSilentAtOtherNews() {
    fixture.getCrowd().received(MicropolisMessage.NEED_RES);

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void soundsTogetherWithTheSignalOfTheNews() {
    MessageSounds news = MessageSounds.forGame(fixture.getSounds(), Runnable::run, music -> {});

    news.received(MicropolisMessage.SCENARIO_WON, null, 0);
    fixture.getCrowd().received(MicropolisMessage.SCENARIO_WON);

    assertThat(fixture.played()).containsExactly("scenario-won", "crowd-cheer-small");
  }
}
