package micropolisj.presentation.playtest;

import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.input.CommandReader;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;

/** Carries out playtest commands and names those that many tests use. */
final class PlaytestCommands {
  static final String NEW_CITY = "{'command':'new','seed':42}";
  static final String NEW_CITY_7 = "{'command':'new','seed':7}";
  static final String AUTOBUDGET_ON = "{'command':'set','option':'AUTOBUDGET','enabled':true}";
  static final String STATUS = "{'command':'status'}";
  static final String FULL_STATUS = "{'command':'status','full':true}";
  static final String EVAL = "{'command':'eval'}";
  static final String STEP_TO_BUDGET = "{'command':'step','steps':5000,'stops':['BUDGET']}";
  static final String FIRE_STATION = "{'command':'tool','tool':'FIRE','x':2,'y':2}";
  static final String UNCHANGED = "{\"changes\":{}}";

  private PlaytestCommands() {}

  /** Carries out commands written with single quotes, which Java strings need not escape. */
  static String run(PlaytestSession session, String... commands) throws CommandException {
    CommandReader reader = new CommandReader();
    String answer = "";
    for (String command : commands) {
      for (Command<?> read : reader.read(command.replace('\'', '"'))) {
        answer = Protocol.JSON.writeValueAsString(session.execute(read));
      }
    }
    return answer;
  }
}
