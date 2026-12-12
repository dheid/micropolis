package micropolisj.playtest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.ObjectWriter;

/**
 * Writes input lines without the folders of the files they name, because a report must not tell
 * where on a computer it was written. The same file always gets the same name.
 */
final class PortableCommands {

  private static final ObjectWriter WRITER =
      Protocol.JSON.writerFor(
          Protocol.JSON.getTypeFactory().constructCollectionType(List.class, Command.class));

  private final CommandReader reader = new CommandReader();
  private final Map<String, String> names = new HashMap<>();

  /** The name in the report of the file a command named. */
  String name(String file) {
    return names.computeIfAbsent(file, unknown -> "city" + (names.size() + 1) + ".cty");
  }

  String line(String line) {
    List<Command<?>> commands;
    try {
      commands = reader.read(line);
    } catch (CommandException e) {
      // rejected again in a replay, without the path it may hold
      return line.contains("\"file\"") ? "{}" : line;
    }
    List<Command<?>> portable = commands.stream().<Command<?>>map(this::portable).toList();
    return portable.equals(commands) ? line : WRITER.writeValueAsString(portable);
  }

  private Command<?> portable(Command<?> command) {
    if (command instanceof LoadCommand load) {
      return new LoadCommand(load.seed(), name(load.file()));
    }
    if (command instanceof SaveCommand save) {
      return new SaveCommand(name(save.file()));
    }
    return command;
  }
}
