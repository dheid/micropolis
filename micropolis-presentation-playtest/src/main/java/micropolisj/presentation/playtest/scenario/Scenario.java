package micropolisj.presentation.playtest.scenario;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.util.List;
import java.util.regex.Pattern;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectWriter;

/**
 * A playtest with a goal, stored as {@code scenarios/NAME.json}: its limits, the token budget of a
 * model that plays it, and the moves that start it, one line of commands each. The moves need no
 * model; a tester plays on with its own commands.
 */
public record Scenario(
    @JsonProperty(required = true) String goal,
    @JsonProperty(required = true) int maxSteps,
    @JsonProperty(required = true) int maxCommands,
    @JsonProperty(required = true) int tokenBudget,
    @JsonProperty(required = true) List<List<Command<?>>> script) {

  private static final Pattern NAME = Pattern.compile("[a-z]+(-[a-z]+)*");

  // Copies the moves, so that a scenario stays as it was read.
  public Scenario {
    script = List.copyOf(script);
  }

  public static Scenario named(String name) throws CommandException {
    if (NAME.matcher(name).matches()) {
      try (InputStream file = Scenario.class.getResourceAsStream("scenarios/" + name + ".json")) {
        if (file != null) {
          return Protocol.JSON.readValue(file, Scenario.class);
        }
      } catch (IOException e) {
        throw new CommandException("cannot read scenario " + name + ": " + e.getMessage(), e);
      }
    }
    throw new CommandException("no such scenario: " + name);
  }

  /** The moves as input, followed by the commands. */
  public InputStream before(InputStream commands) {
    return new SequenceInputStream(
        new ByteArrayInputStream(commandLines().getBytes(UTF_8)), commands);
  }

  /** The moves as input lines. */
  public String commandLines() {
    ObjectWriter writer = Protocol.JSON.writerFor(new TypeReference<List<Command<?>>>() {});
    StringBuilder lines = new StringBuilder();
    for (List<Command<?>> line : script) {
      lines.append(writer.writeValueAsString(line)).append('\n');
    }
    return lines.toString();
  }
}
