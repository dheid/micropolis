package micropolisj.presentation.playtest.verify;

import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * The record of ten years of a town on the map of seed 23: the town of {@link TownPlan} built in
 * stages, then seeded random play beside it from year {@value #YEAR_OF_RANDOM_PLAY} on: tools, undo
 * and redo, the tax rate, the loan, the options, and a fire. The record fails if a stroke of the
 * plan does not build, if a zone has no power, or if the town has fewer than {@value
 * #MIN_POPULATION} people after ten years.
 */
final class TownRecording {

  /** The seed of the player; the same seed plays the same town. */
  private static final long PLAYER_SEED = 2026;

  private static final int YEARS = 10;
  private static final int WEEKS_PER_YEAR = 48;

  /** One week of frames, in which the player acts once. */
  private static final long WEEK = Runs.YEAR / WEEKS_PER_YEAR;

  /** The first year in which the seeded player acts, after the stages of the plan are built. */
  private static final int YEAR_OF_RANDOM_PLAY = 7;

  private static final int YEAR_OF_FIRE = 7;
  private static final int TAX_PERCENT = 9;
  private static final int MIN_POPULATION = 3000;

  private TownRecording() {}

  static RunRecord record() {
    return record(town -> {});
  }

  /** The record, with a hook that sees the city at the end of every week, for reports. */
  static RunRecord record(Consumer<PlayedCity> eachWeek) {
    PlayedCity town = Foundings.newMap();
    List<TownStroke> plan = TownPlan.strokes();
    SeededPlayer player = new SeededPlayer(new Random(PLAYER_SEED));
    start(town);
    for (int year = 0; year < YEARS; year++) {
      buildYear(town, plan, year);
      for (int week = 0; week < WEEKS_PER_YEAR; week++) {
        playWeek(town, player, year, week);
        if (week == 0) {
          checkBuilt(town, plan, year);
        }
        eachWeek.accept(town);
      }
    }
    town.runUntilYears(YEARS);
    checkPopulation(town);
    return town.record();
  }

  /** The loan, the tax rate and the disasters the town starts with. */
  private static void start(PlayedCity town) {
    town.budget().getLoan().borrow(CityLoan.CREDIT_LIMIT);
    town.budget().chooseCityTax(TAX_PERCENT);
    town.getCity().getSettings().toggleDisasters();
  }

  private static void playWeek(PlayedCity town, SeededPlayer player, int year, int week) {
    if (year < YEAR_OF_RANDOM_PLAY) {
      town.run(WEEK);
      return;
    }
    if (week == 0 && year == YEAR_OF_FIRE) {
      town.getHand().fire();
    }
    player.play(town, WEEK);
  }

  /** The strokes of the plan that fall due in this year. */
  private static void buildYear(PlayedCity town, List<TownStroke> plan, int year) {
    for (TownStroke stroke : plan) {
      if (stroke.year() == year) {
        town.getHand().stroke(stroke.tool(), stroke.x(), stroke.y(), stroke.endX(), stroke.endY());
      }
    }
  }

  /** Each stroke of this year must have built on its ground, and every zone must have power. */
  private static void checkBuilt(PlayedCity town, List<TownStroke> plan, int year) {
    CityMap map = town.getCity().getCityMap();
    for (TownStroke stroke : plan) {
      if (stroke.year() != year) {
        continue;
      }
      int tile = map.getTile(stroke.x(), stroke.y()) & TileConstants.NUMBER_MASK;
      if (!isBuilt(stroke.tool(), tile)) {
        throw new IllegalStateException(
            "The stroke "
                + stroke.tool()
                + " at ("
                + stroke.x()
                + ", "
                + stroke.y()
                + ") did not build in year "
                + year
                + "; the money or the ground does not allow it. Check the plan of TownPlan.");
      }
      if (TownPlan.isZone(stroke.tool()) && !map.isTilePowered(stroke.x(), stroke.y())) {
        throw new IllegalStateException(
            "The zone at ("
                + stroke.x()
                + ", "
                + stroke.y()
                + ") has no power a week after it was built in year "
                + year
                + "; check the wires of TownPlan.");
      }
    }
  }

  /** A park grows trees on its ground, so for it any tile but dirt is built. */
  private static boolean isBuilt(MicropolisTool tool, int tile) {
    if (tool == MicropolisTool.PARK) {
      return tile != TileConstants.DIRT;
    }
    return tile != TileConstants.DIRT
        && (tile < TileConstants.TREEBASE || tile > TileConstants.WOODS5);
  }

  private static void checkPopulation(PlayedCity town) {
    int population = town.getCity().getEvaluation().getCityPop();
    if (population < MIN_POPULATION) {
      throw new IllegalStateException(
          "The town has "
              + population
              + " people after ten years, fewer than "
              + MIN_POPULATION
              + "; the town of TownPlan is too small to guard the simulation.");
    }
  }
}
