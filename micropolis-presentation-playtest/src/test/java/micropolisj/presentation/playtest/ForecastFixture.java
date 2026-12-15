package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;

import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import tools.jackson.databind.JsonNode;

/** A small town that has grown for a while, an action on it and what the tests read of answers. */
final class ForecastFixture {

  /** Power, roads and the three kinds of zones, some of them without power, then a tax change. */
  static final String[] TOWN = {
    NEW_CITY,
    "{'command':'set','option':'AUTOBUDGET','enabled':true}",
    "{'command':'set','option':'AUTOBULLDOZE','enabled':true}",
    "{'command':'tool','tool':'POWERPLANT','x':70,'y':55}",
    "{'command':'tool','tool':'WIRE','x':68,'y':55,'toX':64,'toY':55}",
    "{'command':'tool','tool':'ROADS','x':62,'y':58,'toX':72,'toY':58}",
    "{'command':'tool','tool':'RESIDENTIAL','x':64,'y':56}",
    "{'command':'tool','tool':'RESIDENTIAL','x':68,'y':61}",
    "{'command':'tool','tool':'COMMERCIAL','x':64,'y':61}",
    "{'command':'tool','tool':'INDUSTRIAL','x':72,'y':61}",
    "{'command':'step','steps':1200,'stops':[]}",
    "{'command':'tax','percent':9}",
    "{'command':'step','steps':300,'stops':[]}"
  };

  static final String ACTION = "{'command':'tool','tool':'POLICE','x':63,'y':53}";
  static final String FORECAST_300 =
      "{'command':'forecast','tool':'POLICE','x':63,'y':53,'steps':300}";
  static final String STEP_300 = "{'command':'step','steps':300,'stops':[]}";

  private static final String WITH = "with";
  private static final String WITHOUT = "without";
  private static final String FUNDS = "funds";

  private ForecastFixture() {}

  /** A session that did what the town did, then the given commands. */
  static PlaytestSession townThen(String... commands) throws CommandException {
    PlaytestSession session = new PlaytestSession(100_000);
    run(session, TOWN);
    run(session, commands);
    return session;
  }

  /** The values of the city that the session is in now. */
  static String outlookOf(PlaytestSession session) throws CommandException {
    return outlook(json(run(session, FULL_STATUS)));
  }

  /** The values of the city with the action, as the forecast gives them. */
  static String withAction(JsonNode forecast) {
    return outlook(forecast.get(WITH));
  }

  /** The values of the city without the action, as the forecast gives them. */
  static String withoutAction(JsonNode forecast) {
    return outlook(forecast.get(WITHOUT));
  }

  /** The funds of the city with the action minus those without it, as the forecast gives them. */
  static int fundsWithMinusWithout(JsonNode forecast) {
    return forecast.get(WITH).get(FUNDS).asInt() - forecast.get(WITHOUT).get(FUNDS).asInt();
  }

  static int fundsDifference(JsonNode forecast) {
    return forecast.get("difference").get(FUNDS).asInt();
  }

  static JsonNode json(String answer) {
    return Protocol.JSON.readTree(answer);
  }

  private static String outlook(JsonNode node) {
    return node.get(FUNDS)
        + " "
        + node.get("population")
        + " "
        + node.get("demand")
        + " "
        + node.get("score")
        + " "
        + node.get("unpowered");
  }
}
