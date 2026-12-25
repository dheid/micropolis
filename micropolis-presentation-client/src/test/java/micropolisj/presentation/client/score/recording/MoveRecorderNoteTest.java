package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.Arrays;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.RedoMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.move.UndoMove;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class MoveRecorderNoteTest {

  private final RecordedTown town = new RecordedTown().levelled().followed();

  @Test
  void aStrokeAnUndoAndAChangedSpeedAreThreeMovesAtTheirFrames() {
    town.run(3);
    town.use(MicropolisTool.ROADS, 10, 10);
    town.run(5);
    town.getTools().undo();
    town.run(7);
    town.getActions().setSpeed(Speed.FAST);

    assertThat(town.logged())
        .extracting(LoggedMove::framesSince, logged -> logged.move().getClass().getSimpleName())
        .containsExactly(tuple(3L, "ToolMove"), tuple(5L, "UndoMove"), tuple(7L, "OptionsMove"));
  }

  @Test
  void aStrokeThatBuildsNothingIsNotedToo() {
    town.use(MicropolisTool.ROADS, 10, 10);
    town.use(MicropolisTool.ROADS, 10, 10);

    assertThat(town.moves()).hasSize(2);
  }

  @Test
  void aStrokeOfAToolThatTheCityDoesNotOfferIsNotNoted() {
    MicropolisTool offered =
        Arrays.stream(MicropolisTool.values())
            .filter(tool -> tool.getRule().isPresent())
            .findFirst()
            .orElseThrow();
    town.getCity().getSettings().switchRule(offered.getRule().orElseThrow(), /* on= */ false);

    town.use(offered, 10, 10);

    assertThat(town.moves()).noneMatch(ToolMove.class::isInstance);
  }

  @Test
  void aDeclinedDemolitionIsNotNoted() {
    town.use(MicropolisTool.STADIUM, 10, 10);
    town.getFeedback().setDemolitionConfirmed(false);

    town.use(MicropolisTool.BULLDOZER, 10, 10);

    assertThat(town.moves()).hasSize(1);
  }

  @Test
  void anUndoWithNothingToTakeBackIsNotNoted() {
    town.getTools().undo();

    assertThat(town.moves()).isEmpty();
  }

  @Test
  void aRedoIsNoted() {
    town.use(MicropolisTool.ROADS, 10, 10);
    town.getTools().undo();

    town.getTools().redo();

    assertThat(town.moves()).last().isEqualTo(new RedoMove());
  }

  @Test
  void aRedoThatTheCityCannotPayIsNotNoted() {
    town.use(MicropolisTool.ROADS, 10, 10);
    town.getTools().undo();
    town.getCity().getBudget().setTotalFunds(0);

    town.getTools().redo();

    assertThat(town.moves()).last().isEqualTo(new UndoMove());
  }

  @Test
  void aConfirmedDisasterIsNotedBeforeItStrikes() {
    LogSizeAtDisaster watch = new LogSizeAtDisaster(town.getRecorder());
    town.getCity().getCityEvents().subscribe(watch);

    town.getActions().invoke(Disaster.EARTHQUAKE);

    assertThat(watch.getSizes()).containsExactly(1);
  }

  @Test
  void aDeclinedDisasterIsNotNoted() {
    town.getPrompts().setDisasterConfirmed(false);

    town.getActions().invoke(Disaster.FIRE);

    assertThat(town.moves()).noneMatch(DisasterMove.class::isInstance);
  }
}
