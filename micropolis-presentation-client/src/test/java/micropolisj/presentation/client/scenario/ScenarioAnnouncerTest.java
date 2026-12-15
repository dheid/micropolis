package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.scenario.Scenario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScenarioAnnouncerTest {

  private final List<String> messages = new ArrayList<>();
  private boolean enabled = true;
  private final ScenarioAnnouncer announcer = new ScenarioAnnouncer(() -> enabled, messages::add);

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void namesTheScenarioAndItsGoal() {
    announcer.announce(Scenario.DULLSVILLE);

    assertThat(messages)
        .singleElement()
        .asString()
        .contains(Scenario.DULLSVILLE.getTitle())
        .contains("metropolis within 30 years");
  }

  @Test
  void leavesOutTheStoryOfTheBriefing() {
    announcer.announce(Scenario.DULLSVILLE);

    assertThat(messages).singleElement().asString().doesNotContain("bored");
  }

  @Test
  void saysNothingWhileTheOptionIsOff() {
    enabled = false;

    announcer.announce(Scenario.BERN);

    assertThat(messages).isEmpty();
  }
}
