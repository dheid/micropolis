package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class RunReplayerMovesTest {

  private final RecordedPlayer player = new RecordedPlayer(6, GameMode.MODERN, 1);
  private final PlayerActions actions = new PlayerActions(player);

  private City replay() throws ReplayException {
    return new RunReplayer(scenario -> InputStream.nullInputStream())
        .play(player.record(), () -> false)
        .getCity();
  }

  private void road() {
    actions.stroke(new ToolMove(MicropolisTool.ROADS, 30, 40, 70, 40, /* straight= */ false));
    player.run(100);
  }

  @Test
  void undoesAndRedoesLikeTheGame() throws ReplayException {
    road();
    actions.undo();
    actions.redo();
    actions.undo();
    player.run(100);

    assertThat(ReplayForm.bytesOf(replay())).isEqualTo(ReplayForm.bytesOf(player.getCity()));
  }

  @Test
  void switchesTheModeBeforeTheRules() throws ReplayException {
    player.getCity().getSettings().setMode(GameMode.CLASSIC);
    player.getCity().getSettings().setMode(GameMode.MODERN);
    player.getCity().getSettings().switchRule(CityRule.MUNICIPAL_LOAN, /* on= */ false);
    actions.noteOptions();
    road();

    assertThat(ReplayForm.bytesOf(replay())).isEqualTo(ReplayForm.bytesOf(player.getCity()));
  }

  @Test
  void capturesBeforeADisasterAsTheGameDoes() throws ReplayException {
    road();
    player.getLog().note(new DisasterMove(Disaster.EARTHQUAKE));
    player.getCity().getDisasters().earthquake();
    player.run(400);

    assertThat(ReplayForm.bytesOf(replay())).isEqualTo(ReplayForm.bytesOf(player.getCity()));
  }

  @Test
  void notesTheAidOfTheKeyword() throws ReplayException {
    player.getLog().note(new KeywordMove());
    player.getCity().getFundCheat().run();

    assertThat(replay().getRun().getState().orElseThrow().aids())
        .containsExactly(RunAid.FUNDS_KEYWORD);
  }

  @Test
  void notesTheAidOfAnEasierLevel() throws ReplayException {
    player.getCity().getSettings().setGameLevel(0);
    actions.noteOptions();

    assertThat(replay().getRun().getState().orElseThrow().aids())
        .containsExactly(RunAid.EASIER_LEVEL);
  }

  @Test
  void notesTheAidOfAChangedMode() throws ReplayException {
    player.getCity().getSettings().setMode(GameMode.CLASSIC);
    actions.noteOptions();

    assertThat(replay().getRun().getState().orElseThrow().aids())
        .containsExactly(RunAid.CHANGED_RULES);
  }

  @Test
  void goesOnAfterAReloadAsTheGameDoes() throws ReplayException {
    road();
    player.reload(77);
    actions.undo();
    actions.click(MicropolisTool.PARK, 50, 50);
    player.run(400);

    assertThat(ReplayForm.bytesOf(replay())).isEqualTo(ReplayForm.bytesOf(player.getCity()));
  }

  @Test
  void keepsTheAidsOfTheRunThroughAReload() throws ReplayException {
    player.getLog().note(new KeywordMove());
    player.getCity().getFundCheat().run();
    player.reload(77);

    assertThat(replay().getRun().getState().orElseThrow().aids())
        .containsExactly(RunAid.FUNDS_KEYWORD);
  }
}
