package micropolisj.presentation.playtest;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.answer.FilmOutcome;
import micropolisj.presentation.playtest.answer.StepOutcome;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.DifficultyCommand;
import micropolisj.presentation.playtest.command.DisasterCommand;
import micropolisj.presentation.playtest.command.FilmCommand;
import micropolisj.presentation.playtest.command.FundingCommand;
import micropolisj.presentation.playtest.command.FundsCommand;
import micropolisj.presentation.playtest.command.GameScenarioCommand;
import micropolisj.presentation.playtest.command.LoadCommand;
import micropolisj.presentation.playtest.command.NewCommand;
import micropolisj.presentation.playtest.command.SetCommand;
import micropolisj.presentation.playtest.command.StepCommand;
import micropolisj.presentation.playtest.command.TaxCommand;
import micropolisj.presentation.playtest.command.TerrainCommand;
import micropolisj.presentation.playtest.command.ToolCommand;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.report.ReportFolder;
import org.jspecify.annotations.Nullable;

/**
 * The commands that made the played city what it is. The simulation is deterministic (AGENTS.md
 * 6.1), so playing them again on a new session gives a city that goes on exactly as this one does,
 * which a copy of the city file would not: it lacks the cycles, the density maps and the sprites.
 */
@RequiredArgsConstructor
final class CityHistory {

  private final CityFiles files;
  private final List<Command<?>> commands = new ArrayList<>();
  private @Nullable RememberedCityFile loaded;

  /** Remembers a command that was carried out, if it changed the city. */
  void record(Command<?> command, Record result) {
    switch (command) {
      case NewCommand founding -> restart(founding, null);
      case GameScenarioCommand starting -> restart(starting, null);
      case LoadCommand loading -> restart(loading, remember(loading.file()));
      case TerrainCommand drawing -> restart(drawing, remember(drawing.file()));
      case FundsCommand funds -> commands.add(funds);
      case StepCommand step -> commands.add(taken(step, (StepOutcome) result));
      case ToolCommand tool -> commands.add(tool);
      case DisasterCommand disaster -> commands.add(disaster);
      case FilmCommand film -> filmed(film, (FilmOutcome) result);
      case TaxCommand tax -> commands.add(tax);
      case FundingCommand funding -> commands.add(funding);
      case SetCommand option -> commands.add(option);
      case DifficultyCommand difficulty -> commands.add(difficulty);
      default -> {
        // the other commands only look at the city or write files
      }
    }
  }

  /** A new session with the city as it is now, which nothing else can see. */
  PlaytestSession replay() throws CommandException {
    PlaytestSession copy =
        new PlaytestSession(
            Integer.MAX_VALUE,
            new Inspector(new Findings(), () -> 0, Integer.MAX_VALUE),
            null,
            ReportFolder.none(),
            loaded == null ? files : loaded);
    for (Command<?> command : commands) {
      copy.execute(command);
    }
    return copy;
  }

  private void restart(Command<?> start, @Nullable RememberedCityFile file) {
    commands.clear();
    commands.add(start);
    loaded = file;
  }

  private RememberedCityFile remember(String file) {
    try (InputStream in = files.read(file)) {
      return new RememberedCityFile(file, in.readAllBytes());
    } catch (CommandException | IOException e) {
      // the city was loaded from this file a moment ago
      throw new UncheckedIOException("cannot remember " + file, new IOException(e));
    }
  }

  /** A film advances the city like its tool and steps, which a replay takes without filming. */
  private void filmed(FilmCommand film, FilmOutcome outcome) {
    ToolCommand tool = film.tool();
    if (tool != null) {
      commands.add(tool);
    }
    commands.add(new StepCommand(outcome.steps(), Set.of()));
  }

  /** A step that was cut short by a stop or the limit of the session is played again as taken. */
  private static StepCommand taken(StepCommand step, StepOutcome outcome) {
    return new StepCommand(outcome.steps(), step.stops());
  }
}
