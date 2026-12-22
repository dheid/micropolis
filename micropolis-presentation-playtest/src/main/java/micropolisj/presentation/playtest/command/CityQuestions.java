package micropolisj.presentation.playtest.command;

import micropolisj.presentation.playtest.answer.EvaluationReport;
import micropolisj.presentation.playtest.answer.MapSection;
import micropolisj.presentation.playtest.answer.TileReport;
import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import micropolisj.presentation.playtest.forecast.Forecast;
import micropolisj.presentation.playtest.protocol.CommandException;

/** What the player can look at. */
public interface CityQuestions {

  /** The state of the city, whole or as changes since the last answer. */
  Record status(boolean full) throws CommandException;

  /** The budget window. */
  BudgetReport budget() throws CommandException;

  /** The evaluation window. */
  EvaluationReport eval() throws CommandException;

  /** What using a tool would change after some steps, without using it. */
  Forecast forecast(ForecastCommand command) throws CommandException;

  /** What is on one tile. */
  TileReport query(int x, int y) throws CommandException;

  /** The map or a part of it as text. */
  MapSection map(MapCommand section) throws CommandException;
}
