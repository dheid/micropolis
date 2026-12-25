package micropolisj.gameplay.replay;

import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.setting.GameLevel;

/** Refuses a record that lasts too long or holds a move that no player can make. */
final class MoveChecks {

  private MoveChecks() {}

  static void check(RunRecord record) throws ReplayException {
    long left = RunReplayer.MAX_FRAMES;
    for (LoggedMove logged : record.moves()) {
      left = after(left, logged.framesSince());
      if (!isPossible(logged.move())) {
        throw new ReplayException(ReplayProblem.INVALID_MOVE, "impossible: " + logged.move());
      }
    }
    after(left, record.framesAfter());
  }

  private static long after(long left, long frames) throws ReplayException {
    if (frames > left) {
      throw new ReplayException(ReplayProblem.TOO_LONG, "more frames than a replay follows");
    }
    return left - frames;
  }

  private static boolean isPossible(PlayerMove move) {
    return switch (move) {
      case ToolMove stroke ->
          stroke.tool().changesCity()
              && isNear(stroke.startX(), CityMap.DEFAULT_WIDTH)
              && isNear(stroke.endX(), CityMap.DEFAULT_WIDTH)
              && isNear(stroke.startY(), CityMap.DEFAULT_HEIGHT)
              && isNear(stroke.endY(), CityMap.DEFAULT_HEIGHT);
      case RatesMove rates ->
          rates.taxRate() >= 0
              && rates.taxRate() <= CityBudget.MAX_TAX
              && isShare(rates.road())
              && isShare(rates.police())
              && isShare(rates.fire());
      case LoanMove loan ->
          loan.amount() >= -CityLoan.MAXIMUM_DEBT && loan.amount() <= CityLoan.MAXIMUM_DEBT;
      case OptionsMove options -> GameLevel.isValid(options.gameLevel());
      default -> true;
    };
  }

  /**
   * On the map or beside it, at most one map size away. The issue asks for places on the map, but a
   * drag can leave it, so the game notes such places too and the replay has to take them. Farther
   * ones would only cost time.
   */
  private static boolean isNear(int coordinate, int size) {
    return coordinate >= -size && coordinate < 2 * size;
  }

  private static boolean isShare(double share) {
    return share >= 0 && share <= 1;
  }
}
