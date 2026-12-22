package micropolisj.presentation.playtest.command;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.playtest.answer.CityOption;
import micropolisj.presentation.playtest.answer.Difficulty;
import micropolisj.presentation.playtest.answer.StopReason;
import micropolisj.presentation.playtest.answer.budget.Department;
import micropolisj.presentation.playtest.command.loan.BorrowCommand;
import micropolisj.presentation.playtest.picture.PictureView;
import micropolisj.presentation.playtest.protocol.Protocol;

/** How to talk to the playtest, with an example of every command. */
record Help(int protocol, List<String> notes, List<HelpEntry> commands) {

  static Help overview() {
    return new Help(
        Protocol.VERSION,
        List.of(
            "One command object per line, or an array of them; the rest is skipped"
                + " after an error.",
            "Defaults may be omitted."),
        List.of(
            new HelpEntry(new NewCommand(42, Difficulty.EASY), "found a city; EASY MEDIUM HARD"),
            new HelpEntry(new LoadCommand(1, "my.cty"), "load a city"),
            new HelpEntry(new TerrainCommand(1, "terrain.txt"), "empty city on a sketch"),
            new HelpEntry(new FundsCommand(100_000), "only after terrain"),
            new HelpEntry(
                new GameScenarioCommand(1, Scenario.BERN), "scenario: " + names(Scenario.values())),
            new HelpEntry(new SaveCommand("my.cty"), "save the city"),
            new HelpEntry(
                new StepCommand(768, Set.of(StopReason.DISASTER)),
                "768 steps = 1 year; stops "
                    + names(StopReason.values())
                    + ", default all but"
                    + " MILESTONE"),
            new HelpEntry(
                new ToolCommand(MicropolisTool.ROADS, 1, 7, 14, 7),
                names(
                        Arrays.stream(MicropolisTool.values())
                            .filter(MicropolisTool::changesCity)
                            .toArray(MicropolisTool[]::new))
                    + "; toX toY drag"),
            new HelpEntry(
                new ForecastCommand(MicropolisTool.ROADS, 1, 7, 14, 7, 100),
                "tool, + steps 1-10000: city with and without it"),
            new HelpEntry(new DisasterCommand(Disaster.FIRE), names(Disaster.values())),
            new HelpEntry(new TaxCommand(7), "0-20"),
            new HelpEntry(
                new FundingCommand(Department.ROAD, 100), names(Department.values()) + ", 0-100"),
            new HelpEntry(new BorrowCommand(3000), "modern mode, or repay"),
            new HelpEntry(
                new SetCommand(CityOption.AUTOBUDGET, /* enabled= */ true),
                names(CityOption.values())),
            new HelpEntry(new DifficultyCommand(Difficulty.HARD), "set difficulty"),
            new HelpEntry(new StatusCommand(/* full= */ false), "changes, or all if full"),
            new HelpEntry(new BudgetCommand(), "budget"),
            new HelpEntry(new EvalCommand(), "score and problems"),
            new HelpEntry(new QueryCommand(10, 10), "one tile"),
            new HelpEntry(new MapCommand(0, 0, 40, 20), "at most 1600 tiles; none: whole map"),
            new HelpEntry(
                new ScreenshotCommand(
                    PictureView.MAP, null, null, null, null, null, null, null, null),
                names(PictureView.values())
                    + "; needs --report; x y width height: MAP section, x y: ZONE, zoom 2-16,"
                    + " overlay: MINIMAP, finding F1, locale de"),
            new HelpEntry(
                new FilmCommand(
                    240, null, null, null, null, null, null, null, null, null, null, null),
                "MP4, 4 = 1 s"),
            new HelpEntry(new QuitCommand(), "end")));
  }

  private static String names(Enum<?>... values) {
    return String.join(" ", Arrays.stream(values).map(Enum::name).toList());
  }
}
