package micropolisj.presentation.playtest.sweep;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.FilmCommand;
import micropolisj.presentation.playtest.command.GameScenarioCommand;
import micropolisj.presentation.playtest.command.LoadCommand;
import micropolisj.presentation.playtest.command.NewCommand;
import micropolisj.presentation.playtest.command.SaveCommand;
import micropolisj.presentation.playtest.command.ScreenshotCommand;
import micropolisj.presentation.playtest.command.TerrainCommand;
import micropolisj.presentation.playtest.input.CommandReader;
import micropolisj.presentation.playtest.protocol.CommandException;

/** The input lines of a sweep, read once and played by every run. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class SweepScript {

  private final String lines;

  /**
   * Reads all lines and refuses the commands that write files, which the runs would write over each
   * other. A line that cannot be read stays as it is, so that every run rejects it.
   */
  public static SweepScript read(BufferedReader input) throws IOException, CommandException {
    StringWriter text = new StringWriter();
    input.transferTo(text);
    CommandReader reader = new CommandReader();
    for (String line : text.toString().lines().filter(line -> !line.isBlank()).toList()) {
      refuseFiles(reader, line.strip());
    }
    return new SweepScript(text.toString());
  }

  private static void refuseFiles(CommandReader reader, String line) throws CommandException {
    for (Command<?> command : commands(reader, line)) {
      if (command instanceof SaveCommand
          || command instanceof ScreenshotCommand
          || command instanceof FilmCommand) {
        throw new CommandException("--seeds cannot play a script with save, screenshot or film");
      }
    }
  }

  private static List<Command<?>> commands(CommandReader reader, String line) {
    try {
      return reader.read(line);
    } catch (CommandException e) {
      return List.of();
    }
  }

  /** The lines from the start, for one run. */
  public BufferedReader open() {
    return new BufferedReader(new StringReader(lines));
  }

  /** The command with the seed of a run, if it founds a city. */
  public static Command<?> withSeed(Command<?> command, long seed) {
    if (command instanceof NewCommand founded) {
      return new NewCommand(seed, founded.difficulty());
    }
    if (command instanceof LoadCommand load) {
      return new LoadCommand(seed, load.file());
    }
    if (command instanceof TerrainCommand terrain) {
      return new TerrainCommand(seed, terrain.file());
    }
    if (command instanceof GameScenarioCommand scenario) {
      return new GameScenarioCommand(seed, scenario.name());
    }
    return command;
  }
}
