package micropolisj.gameplay.replay;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.economy.LoanControl;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.RedoMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.move.UndoMove;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;

/** What a {@link RecordedPlayer} does to its city and notes in its log. */
@RequiredArgsConstructor
final class PlayerActions {

  private final RecordedPlayer player;

  void stroke(ToolMove move) {
    player.getLog().note(move);
    ToolStroke stroke =
        move.tool().beginStroke(player.getCity().getToolTarget(), move.startX(), move.startY());
    stroke.setStraight(move.straight());
    stroke.dragTo(move.endX(), move.endY());
    player.getStrokes().apply(stroke);
  }

  void click(MicropolisTool tool, int x, int y) {
    stroke(new ToolMove(tool, x, y, x, y, /* straight= */ false));
  }

  void undo() {
    player.getLog().note(new UndoMove());
    player.getStrokes().undo(player.getCity().getToolTarget());
  }

  void redo() {
    player.getLog().note(new RedoMove());
    player.getStrokes().redo(player.getCity().getToolTarget());
  }

  /** Notes the options as they are now, after the test changed them. */
  void noteOptions() {
    CityOptions options = player.getCity().getSettings().getOptions();
    player
        .getLog()
        .note(
            new OptionsMove(
                options.autoBulldoze(),
                options.autoBudget(),
                options.autoGo(),
                options.simSpeed(),
                options.noDisasters(),
                options.gameLevel(),
                options.mode(),
                options.rules()));
  }

  void rates(int tax, double road, double police, double fire) {
    player.getLog().note(new RatesMove(tax, road, police, fire));
    City city = player.getCity();
    city.getBudget().setCityTax(tax);
    city.getBudget().setRoadPercent(road);
    city.getBudget().setPolicePercent(police);
    city.getBudget().setFirePercent(fire);
  }

  /** Borrows or repays and notes what the loan changed by, as the game does. */
  void loan(int amount) {
    LoanControl loan = player.getCity().getBudget().getLoan();
    int before = loan.getDebt();
    if (amount > 0) {
      loan.borrow(amount);
    } else {
      loan.repay(-amount);
    }
    if (loan.getDebt() != before) {
      player.getLog().note(new LoanMove(loan.getDebt() - before));
    }
  }
}
