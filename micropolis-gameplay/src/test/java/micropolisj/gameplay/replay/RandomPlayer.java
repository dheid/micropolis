package micropolisj.gameplay.replay;

import java.util.Random;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.move.CaptureMove;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;

/** A player whose choices follow a seed; it does a bit of everything a player can do. */
final class RandomPlayer {

  /** Frames of one year: 48 weeks of 16 steps of 2 frames. */
  static final int FRAMES_PER_YEAR = 48 * 16 * 2;

  private static final MicropolisTool[] TOOLS = {
    MicropolisTool.ROADS,
    MicropolisTool.RAIL,
    MicropolisTool.WIRE,
    MicropolisTool.BULLDOZER,
    MicropolisTool.PARK,
    MicropolisTool.RESIDENTIAL,
    MicropolisTool.COMMERCIAL,
    MicropolisTool.INDUSTRIAL,
    MicropolisTool.POLICE,
    MicropolisTool.POWERPLANT
  };

  private static final int MOVES_PER_YEAR = 16;

  private final Random dice;
  private final RecordedPlayer player;
  private final PlayerActions actions;

  RandomPlayer(long seed) {
    dice = new Random(seed);
    player = new RecordedPlayer(seed, GameMode.MODERN, 0);
    actions = new PlayerActions(player);
  }

  /** Plays for the given years and returns the player with the log of all it did. */
  RecordedPlayer play(int years) {
    for (int i = 0; i < years * MOVES_PER_YEAR; i++) {
      move();
      player.run(FRAMES_PER_YEAR / MOVES_PER_YEAR);
    }
    return player;
  }

  private void move() {
    switch (dice.nextInt(16)) {
      case 0 -> actions.undo();
      case 1 -> actions.redo();
      case 2 -> actions.rates(dice.nextInt(21), dice.nextDouble(), dice.nextDouble(), 1.0);
      case 3, 4, 5 -> other();
      default -> build();
    }
  }

  private void build() {
    MicropolisTool tool = TOOLS[dice.nextInt(TOOLS.length)];
    int x = 20 + dice.nextInt(80);
    int y = 20 + dice.nextInt(60);
    boolean drags = tool.getSize() == 1;
    actions.stroke(
        new ToolMove(
            tool,
            x,
            y,
            drags ? x + dice.nextInt(12) : x,
            drags ? y + dice.nextInt(3) : y,
            dice.nextBoolean()));
  }

  private void other() {
    switch (dice.nextInt(7)) {
      case 0 -> player.reload(dice.nextLong());
      case 1 -> {
        player.getLog().note(new CaptureMove());
        player.getCity().getStorage().getCheckpoints().capture();
      }
      case 2 -> {
        player.getCity().getSettings().toggleDisasters();
        actions.noteOptions();
      }
      case 3 -> {
        player.getCity().getSettings().toggleAutoBulldoze();
        actions.noteOptions();
      }
      case 4 -> order(Disaster.FIRE);
      case 5 -> {
        player.getLog().note(new KeywordMove());
        player.getCity().getFundCheat().run();
      }
      default -> {
        player.getCity().getSettings().switchRule(CityRule.MUNICIPAL_LOAN, /* on= */ true);
        actions.noteOptions();
        actions.loan(dice.nextBoolean() ? 1000 : -500);
      }
    }
  }

  private void order(Disaster disaster) {
    player.getLog().note(new DisasterMove(disaster));
    player.getCity().getDisasters().fire();
  }
}
