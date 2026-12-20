package micropolisj.presentation.client.history;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import org.junit.jupiter.api.Test;

class TimeTravelRestoreTest {

  private static final int FRAMES_PER_YEAR = 48 * 16 * 2;

  private final City city = new City(new Random(1));
  private final PlayedHistory history = new PlayedHistory(() -> city, () -> true);
  private final UnsavedChanges changes = new UnsavedChanges();
  private final Answers answers = new Answers();

  private final SimulationPause pause =
      new SimulationPause() {
        @Override
        public void whilePaused(Runnable action) {
          action.run();
        }

        @Override
        public <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question) {
          return question.get().toCompletableFuture();
        }
      };

  private TimeTravelRestore restore() {
    CityHost host = new SameCityHost(city);
    return new TimeTravelRestore(
        history, host, view -> completedStage(answers.getPlace()), answers, pause, changes);
  }

  private void playTwoYears() {
    for (int i = 0; i < 2 * FRAMES_PER_YEAR; i++) {
      city.getSimulation().step().animate();
      history.stepped();
    }
  }

  private int year() {
    return city.getSimulation().time().getCityTime() / 48;
  }

  @Test
  void takesTheCityBackToTheChosenMoment() {
    playTwoYears();
    answers.setPlace(Optional.of(2));

    restore().choose();

    assertThat(year()).isZero();
  }

  @Test
  void keepsTheSpeedThePlayerChose() {
    city.getSettings().setSpeed(Speed.SUPER_FAST);
    playTwoYears();
    city.getSettings().setSpeed(Speed.PAUSED);
    answers.setPlace(Optional.of(2));

    restore().choose();

    assertThat(city.getSettings().getOptions().simSpeed()).isEqualTo(Speed.PAUSED);
  }

  @Test
  void countsAsAChangeToSave() {
    playTwoYears();
    answers.setPlace(Optional.of(2));

    restore().choose();

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void keepsTheCityWhenNothingIsChosen() {
    playTwoYears();

    restore().choose();

    assertThat(year()).isEqualTo(2);
  }

  @Test
  void keepsTheCityWhenTheMayorDeclines() {
    playTwoYears();
    answers.setPlace(Optional.of(2));
    answers.setConfirmed(false);

    restore().choose();

    assertThat(year()).isEqualTo(2);
  }
}
