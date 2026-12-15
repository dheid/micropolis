package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.ForecastFixture.ACTION;
import static micropolisj.presentation.playtest.ForecastFixture.FORECAST_300;
import static micropolisj.presentation.playtest.ForecastFixture.STEP_300;
import static micropolisj.presentation.playtest.ForecastFixture.TOWN;
import static micropolisj.presentation.playtest.ForecastFixture.json;
import static micropolisj.presentation.playtest.ForecastFixture.outlookOf;
import static micropolisj.presentation.playtest.ForecastFixture.townThen;
import static micropolisj.presentation.playtest.ForecastFixture.withAction;
import static micropolisj.presentation.playtest.ForecastFixture.withoutAction;
import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.playtest.command.SaveCommand;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;

/** The forecast of an action is what taking the action and stepping gives. */
class PlaytestForecastTest {

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void theTownHasGrownBeforeTheForecast() throws CommandException {
    run(session, TOWN);

    assertThat(json(run(session, FULL_STATUS)).get("population").asInt()).isPositive();
  }

  @Test
  void theFutureWithTheActionIsWhatTheActionAndStepsGive() throws CommandException {
    run(session, TOWN);
    JsonNode forecast = json(run(session, FORECAST_300));

    assertThat(withAction(forecast)).isEqualTo(outlookOf(townThen(ACTION, STEP_300)));
  }

  @Test
  void theFutureWithoutTheActionIsWhatSteppingAloneGives() throws CommandException {
    run(session, TOWN);
    JsonNode forecast = json(run(session, FORECAST_300));

    assertThat(withoutAction(forecast)).isEqualTo(outlookOf(townThen(STEP_300)));
  }

  @Test
  void aStepCutShortByTheLimitIsPlayedAsTaken() throws CommandException {
    PlaytestSession limited = new PlaytestSession(150);
    run(limited, NEW_CITY, "{'command':'step','steps':1000,'stops':[]}");
    JsonNode forecast = json(run(limited, FORECAST_300));

    PlaytestSession wider = new PlaytestSession(450);
    run(wider, NEW_CITY, "{'command':'step','steps':150,'stops':[]}", ACTION, STEP_300);

    assertThat(withAction(forecast)).isEqualTo(outlookOf(wider));
  }

  @Test
  void aLoadedCityIsForecastFromTheFileAsItWasWhenLoaded(@TempDir Path folder)
      throws CommandException {
    Path file = folder.resolve("town.cty");
    run(session, TOWN);
    run(session, Protocol.JSON.writeValueAsString(new SaveCommand(file.toString())));
    String load = "{'command':'load','seed':5,'file':" + SessionRun.quoted(file) + "}";
    PlaytestSession loaded = new PlaytestSession(100_000);
    run(loaded, load);
    PlaytestSession real = new PlaytestSession(100_000);
    run(real, load, ACTION, STEP_300);
    // the city of the file moves on and is saved again, after the session loaded it
    run(session, STEP_300, Protocol.JSON.writeValueAsString(new SaveCommand(file.toString())));

    JsonNode forecast = json(run(loaded, FORECAST_300));

    assertThat(withAction(forecast)).isEqualTo(outlookOf(real));
  }
}
