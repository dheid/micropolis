package micropolisj.gameplay.replay;

import com.google.common.collect.Sets;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Disasters;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.economy.LoanControl;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.tool.ToolHistory;
import micropolisj.gameplay.tool.ToolStroke;

/** What the moves do to the parts of a city, the same calls that the game makes. */
final class MoveEffects {

  private MoveEffects() {}

  static void stroke(City city, ToolHistory strokes, ToolMove move) throws ReplayException {
    if (move.tool().getRule().filter(rule -> !city.getToolTarget().hasRule(rule)).isPresent()) {
      throw refused("the city does not offer the tool " + move.tool());
    }
    ToolStroke stroke = move.tool().beginStroke(city.getToolTarget(), move.startX(), move.startY());
    stroke.setStraight(move.straight());
    stroke.dragTo(move.endX(), move.endY());
    strokes.apply(stroke);
  }

  /** The mode comes first, because choosing it resets the rules. */
  static void options(CitySettings settings, OptionsMove move) {
    if (move.mode() != settings.getOptions().mode()) {
      settings.setMode(move.mode());
    }
    for (CityRule rule :
        Sets.symmetricDifference(settings.getOptions().rules(), move.rules()).immutableCopy()) {
      settings.switchRule(rule, move.rules().contains(rule));
    }
    if (move.gameLevel() != settings.getOptions().gameLevel()) {
      settings.setGameLevel(move.gameLevel());
    }
    switches(settings, move);
  }

  private static void switches(CitySettings settings, OptionsMove move) {
    CityOptions options = settings.getOptions();
    if (move.autoBulldoze() != options.autoBulldoze()) {
      settings.toggleAutoBulldoze();
    }
    if (move.autoBudget() != options.autoBudget()) {
      settings.toggleAutoBudget();
    }
    if (move.autoGo() != options.autoGo()) {
      settings.toggleAutoGo();
    }
    if (move.noDisasters() != options.noDisasters()) {
      settings.toggleDisasters();
    }
    if (move.speed() != options.simSpeed()) {
      settings.setSpeed(move.speed());
    }
  }

  static void rates(CityBudget budget, RatesMove move) {
    budget.setCityTax(move.taxRate());
    budget.setRoadPercent(move.road());
    budget.setPolicePercent(move.police());
    budget.setFirePercent(move.fire());
  }

  /** Borrows or repays what the move says, which must be what the game offers. */
  static void loan(CityBudget budget, LoanMove move) throws ReplayException {
    LoanControl loan = budget.getLoan();
    int amount = move.amount();
    int repayable = Math.max(0, Math.min(loan.getDebt(), budget.getTotalFunds()));
    if (amount > loan.getAvailableCredit() || -amount > repayable) {
      throw refused("the loan cannot change by " + amount);
    }
    if (amount > 0) {
      loan.borrow(amount);
    } else {
      loan.repay(-amount);
    }
  }

  static void disaster(Disasters disasters, DisasterMove move) {
    // a meltdown or an air crash without what it takes does nothing, as in the game
    switch (move.disaster()) {
      case MONSTER -> disasters.monster();
      case FIRE -> disasters.fire();
      case FLOOD -> disasters.flood();
      case MELTDOWN -> disasters.meltdown();
      case TORNADO -> disasters.tornado();
      case EARTHQUAKE -> disasters.earthquake();
      case AIR_CRASH -> disasters.airCrash();
    }
  }

  private static ReplayException refused(String what) {
    return new ReplayException(ReplayProblem.INVALID_MOVE, what);
  }
}
