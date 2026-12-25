package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.EVAL;
import static micropolisj.presentation.playtest.PlaytestCommands.FULL_STATUS;
import static micropolisj.presentation.playtest.PlaytestCommands.NEW_CITY;
import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The run that a new city begins, as the answers tell it. */
class PlaytestRunTest {

  private static final String TWELVE_YEARS = "{'command':'step','steps':9232,'stops':[]}";

  private final PlaytestSession session = new PlaytestSession(100_000);

  @Test
  void aNewCityClosesTwelveYearsOfItsRun() throws CommandException {
    assertThat(run(session, NEW_CITY, TWELVE_YEARS, EVAL)).contains("\"run\":{\"years\":12,");
  }

  @Test
  void aLowerDifficultyInTheMiddleAddsItsAid() throws CommandException {
    assertThat(
            run(
                session,
                "{'command':'new','seed':42,'difficulty':'MEDIUM'}",
                "{'command':'step','steps':2304,'stops':[]}",
                "{'command':'difficulty','difficulty':'EASY'}",
                EVAL))
        .contains("\"aids\":[\"EASIER_LEVEL\"]");
  }

  @Test
  void choicesOfTheFirstWeekBelongToTheStart() throws CommandException {
    assertThat(
            run(session, NEW_CITY, "{'command':'set','option':'MODERN_MODE','enabled':true}", EVAL))
        .contains("\"aids\":[]");
  }

  @Test
  void aModeSwitchedLaterIsAnAid() throws CommandException {
    assertThat(
            run(
                session,
                NEW_CITY,
                "{'command':'step','steps':32,'stops':[]}",
                "{'command':'set','option':'MODERN_MODE','enabled':true}",
                EVAL))
        .contains("\"aids\":[\"CHANGED_RULES\"]");
  }

  @Test
  void aLoadedFileWithoutARunHasNoMember(@TempDir Path folder) throws CommandException {
    Path saved = folder.resolve("sketch.cty");
    run(
        session,
        "{'command':'terrain','seed':1,'file':'" + PlaytestTerrainTest.SKETCH + "'}",
        "{'command':'save','file':" + SessionRun.quoted(saved) + "}");

    assertThat(
            run(
                new PlaytestSession(100),
                "{'command':'load','seed':1,'file':" + SessionRun.quoted(saved) + "}",
                EVAL))
        .doesNotContain("\"run\"");
  }

  @Test
  void theStatusTellsTheRunToo() throws CommandException {
    assertThat(run(session, NEW_CITY, FULL_STATUS)).contains("\"run\":{\"years\":0,");
  }
}
