package micropolisj.presentation.client.audio;

import static micropolisj.gameplay.event.MicropolisMessage.GOAL_REACHED;
import static micropolisj.gameplay.event.MicropolisMessage.POP_50K_REACHED;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

/** The goal of a big city and a milestone take the same population, so they often come together. */
class GoalWithMilestoneTest {
  private static final String MILESTONE = "modern/milestone";
  private static final String GOAL = "modern/news-milestone";

  private final MessageSoundsFixture fixture = new MessageSoundsFixture();

  private void receiveAfterSeconds(int seconds, MicropolisMessage message, int cityTime) {
    fixture.getClock().addAndGet(seconds * 1_000L);
    fixture.getNews().received(message, /* location= */ null, cityTime);
  }

  @Test
  void holdsTheSoundOfTheGoalBackWhileTheMilestoneIsHeard() {
    receiveAfterSeconds(0, POP_50K_REACHED, 100);
    receiveAfterSeconds(1, GOAL_REACHED, 101);

    assertThat(fixture.played()).containsExactly(MILESTONE);
  }

  @Test
  void doesNotCountAGoalAsHeardThatWasHeldBack() {
    receiveAfterSeconds(0, POP_50K_REACHED, 100);
    receiveAfterSeconds(1, GOAL_REACHED, 101);
    fixture.getCues().clear();
    receiveAfterSeconds(4, GOAL_REACHED, 102);

    assertThat(fixture.played()).containsExactly(GOAL);
  }

  @Test
  void startsTheMilestoneThoughTheGoalIsStillHeard() {
    receiveAfterSeconds(0, GOAL_REACHED, 100);
    receiveAfterSeconds(1, POP_50K_REACHED, 101);

    assertThat(fixture.played()).containsExactly(GOAL, MILESTONE);
  }
}
