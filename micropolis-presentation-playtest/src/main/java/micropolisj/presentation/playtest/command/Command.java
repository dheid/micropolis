package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import micropolisj.presentation.playtest.command.loan.BorrowCommand;
import micropolisj.presentation.playtest.command.loan.RepayCommand;
import micropolisj.presentation.playtest.command.rule.RuleCommand;
import micropolisj.presentation.playtest.protocol.CommandException;

/** One command of the protocol, read from a JSON object whose member "command" names it. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "command")
@JsonSubTypes({
  @JsonSubTypes.Type(value = NewCommand.class, name = "new"),
  @JsonSubTypes.Type(value = LoadCommand.class, name = "load"),
  @JsonSubTypes.Type(value = TerrainCommand.class, name = "terrain"),
  @JsonSubTypes.Type(value = GameScenarioCommand.class, name = "scenario"),
  @JsonSubTypes.Type(value = FundsCommand.class, name = "funds"),
  @JsonSubTypes.Type(value = SaveCommand.class, name = "save"),
  @JsonSubTypes.Type(value = StepCommand.class, name = "step"),
  @JsonSubTypes.Type(value = ToolCommand.class, name = "tool"),
  @JsonSubTypes.Type(value = ForecastCommand.class, name = "forecast"),
  @JsonSubTypes.Type(value = DisasterCommand.class, name = "disaster"),
  @JsonSubTypes.Type(value = TaxCommand.class, name = "tax"),
  @JsonSubTypes.Type(value = FundingCommand.class, name = "funding"),
  @JsonSubTypes.Type(value = BorrowCommand.class, name = "borrow"),
  @JsonSubTypes.Type(value = RepayCommand.class, name = "repay"),
  @JsonSubTypes.Type(value = SetCommand.class, name = "set"),
  @JsonSubTypes.Type(value = RuleCommand.class, name = "rule"),
  @JsonSubTypes.Type(value = DifficultyCommand.class, name = "difficulty"),
  @JsonSubTypes.Type(value = StatusCommand.class, name = "status"),
  @JsonSubTypes.Type(value = BudgetCommand.class, name = "budget"),
  @JsonSubTypes.Type(value = EvalCommand.class, name = "eval"),
  @JsonSubTypes.Type(value = QueryCommand.class, name = "query"),
  @JsonSubTypes.Type(value = MapCommand.class, name = "map"),
  @JsonSubTypes.Type(value = ScreenshotCommand.class, name = "screenshot"),
  @JsonSubTypes.Type(value = FilmCommand.class, name = "film"),
  @JsonSubTypes.Type(value = HelpCommand.class, name = "help"),
  @JsonSubTypes.Type(value = QuitCommand.class, name = "quit")
})
@FunctionalInterface
public interface Command<R extends Record> {

  /** Carries the command out and returns the result. */
  R execute(Playing playing) throws CommandException;
}
