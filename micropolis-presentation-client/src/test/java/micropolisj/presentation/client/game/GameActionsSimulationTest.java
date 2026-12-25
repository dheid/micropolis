package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import micropolisj.gameplay.City;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;

class GameActionsSimulationTest {
  private final City city = new City(new Random(1));
  private final UnsavedChanges changes = new UnsavedChanges();
  private final RecordingSimulation simulation = new RecordingSimulation();
  private final List<MicropolisMessage> messages = new ArrayList<>();
  private final FakeDestructionPrompts prompts = new FakeDestructionPrompts();
  private final GameActions actions =
      new GameActions(
          city::getSettings,
          city::getDisasters,
          changes,
          simulation,
          new UserSettings(new FakePreferenceStore()),
          messages::add,
          prompts,
          move -> {});

  @Test
  void changingTheSpeedStopsAndStartsTheSimulation() {
    actions.setSpeed(Speed.FAST);

    assertThat(simulation.getEvents()).containsExactly("stop", "start");
  }

  @Test
  void pausingTheCityStopsIt() {
    actions.chooseSpeed(Speed.PAUSED);

    assertThat(city.getSettings().getOptions().simSpeed()).isEqualTo(Speed.PAUSED);
  }

  @Test
  void choosingThePauseAgainResumesThePreviousSpeed() {
    actions.setSpeed(Speed.FAST);
    actions.chooseSpeed(Speed.PAUSED);
    actions.chooseSpeed(Speed.PAUSED);

    assertThat(city.getSettings().getOptions().simSpeed()).isEqualTo(Speed.FAST);
  }

  @Test
  void choosingASpeedWhilePausedRunsTheChosenSpeed() {
    actions.chooseSpeed(Speed.PAUSED);
    actions.chooseSpeed(Speed.SLOW);

    assertThat(city.getSettings().getOptions().simSpeed()).isEqualTo(Speed.SLOW);
  }

  @Test
  void aConfirmedDisasterNeedsSaving() {
    actions.invoke(Disaster.FIRE);

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void aDeclinedDisasterChangesNothing() {
    prompts.setDisasterConfirmed(false);
    actions.invoke(Disaster.FIRE);

    assertThat(changes.isDirty()).isFalse();
  }

  @Test
  void aMeltdownWithoutPlantsIsExplained() {
    actions.invoke(Disaster.MELTDOWN);

    assertThat(messages).containsExactly(MicropolisMessage.NO_NUCLEAR_PLANTS);
  }

  @Test
  void anAirCrashWithoutAirportIsExplained() {
    actions.invoke(Disaster.AIR_CRASH);

    assertThat(messages).containsExactly(MicropolisMessage.NO_AIRPLANE);
  }

  @Test
  void aDisasterWaitsForTheAnswer() {
    prompts.setAnswered(new CompletableFuture<>());
    actions.invoke(Disaster.FIRE);

    assertThat(changes.isDirty()).isFalse();
  }

  @Test
  void aDisasterConfirmedLaterNeedsSaving() {
    CompletableFuture<Boolean> answer = new CompletableFuture<>();
    prompts.setAnswered(answer);
    actions.invoke(Disaster.FIRE);
    answer.complete(true);

    assertThat(changes.isDirty()).isTrue();
  }
}
