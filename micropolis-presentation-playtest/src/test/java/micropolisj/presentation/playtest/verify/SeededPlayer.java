package micropolisj.presentation.playtest.verify;

import java.util.Random;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * Plays like a person who clicks at random: tools, undo and redo, the tax rate, the loan and the
 * options. Its choices come from one seeded generator, so the same seed plays the same game.
 */
@RequiredArgsConstructor
final class SeededPlayer {

  /** How often the player acts; a year of 1536 frames divides into 48 such steps. */
  static final int FRAMES_PER_ACTION = 32;

  /** The kinds of strokes; every other kind of action follows them in the dice. */
  private static final int STROKE_KINDS = 5;

  private static final int OTHER_KINDS = 5;

  /** The highest tax the random player sets, which the town of the record can bear. */
  private static final int MAX_TAX_PERCENT = 12;

  private static final int MAX_LOAN = 500;
  private static final int MAX_STROKE = 6;

  /** The land beside the town, west of it, where the random strokes build or fail to build. */
  private static final int FIRST_X = 60;

  private static final int LAST_X = 82;
  private static final int FIRST_Y = 6;
  private static final int LAST_Y = 60;
  private static final int OPTION_KINDS = 4;
  private static final MicropolisTool[] TOOLS = {
    MicropolisTool.ROADS,
    MicropolisTool.WIRE,
    MicropolisTool.RESIDENTIAL,
    MicropolisTool.COMMERCIAL,
    MicropolisTool.INDUSTRIAL,
    MicropolisTool.FIRE,
    MicropolisTool.POLICE,
    MicropolisTool.PARK,
    MicropolisTool.BULLDOZER,
    MicropolisTool.POWERPLANT
  };

  private final Random random;

  /** Plays the frames, which must be a whole number of actions. */
  void play(PlayedCity town, long frames) {
    for (long frame = 0; frame < frames; frame += FRAMES_PER_ACTION) {
      act(town);
      town.run(FRAMES_PER_ACTION);
    }
  }

  private void act(PlayedCity town) {
    int kind = random.nextInt(STROKE_KINDS + OTHER_KINDS);
    if (kind < STROKE_KINDS) {
      stroke(town);
    } else {
      other(town, kind - STROKE_KINDS);
    }
  }

  private void other(PlayedCity town, int kind) {
    switch (kind) {
      case 0 -> town.getHand().undo();
      case 1 -> town.getHand().redo();
      case 2 -> town.budget().chooseCityTax(random.nextInt(MAX_TAX_PERCENT + 1));
      case 3 -> loan(town);
      default -> option(town);
    }
  }

  private void stroke(PlayedCity town) {
    int x = between(FIRST_X, LAST_X);
    int y = between(FIRST_Y, LAST_Y);
    MicropolisTool tool = TOOLS[random.nextInt(TOOLS.length)];
    town.getHand()
        .stroke(tool, x, y, x + random.nextInt(MAX_STROKE), y + random.nextInt(MAX_STROKE));
  }

  private void loan(PlayedCity town) {
    int amount = 1 + random.nextInt(MAX_LOAN);
    if (random.nextBoolean()) {
      town.budget().getLoan().borrow(amount);
    } else {
      town.budget().getLoan().repay(amount);
    }
  }

  private void option(PlayedCity town) {
    switch (random.nextInt(OPTION_KINDS)) {
      case 0 -> town.getCity().getSettings().toggleAutoBudget();
      case 1 -> town.getCity().getSettings().toggleAutoBulldoze();
      case 2 -> town.getCity().getSettings().toggleAutoGo();
      default -> town.getCity().getSettings().toggleDisasters();
    }
  }

  private int between(int first, int last) {
    return first + random.nextInt(last - first + 1);
  }
}
