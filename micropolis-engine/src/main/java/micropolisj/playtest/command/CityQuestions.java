package micropolisj.playtest.command;

import micropolisj.playtest.answer.BudgetReport;
import micropolisj.playtest.answer.EvaluationReport;
import micropolisj.playtest.answer.MapSection;
import micropolisj.playtest.answer.TileReport;
import micropolisj.playtest.protocol.CommandException;

/** What the player can look at. */
public interface CityQuestions {

  /** The state of the city, whole or as changes since the last answer. */
  Record status(boolean full) throws CommandException;

  /** The budget window. */
  BudgetReport budget() throws CommandException;

  /** The evaluation window. */
  EvaluationReport eval() throws CommandException;

  /** What is on one tile. */
  TileReport query(int x, int y) throws CommandException;

  /** The map or a part of it as text. */
  MapSection map(MapCommand section) throws CommandException;
}
