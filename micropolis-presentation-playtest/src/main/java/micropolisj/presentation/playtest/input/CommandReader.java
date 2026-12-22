package micropolisj.presentation.playtest.input;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.protocol.Protocol;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.exc.InvalidTypeIdException;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

/** Reads an input line: one command object or an array of them. */
public final class CommandReader {

  private static final String MISSING_MEMBER = "Missing required creator property";

  private final ObjectReader reader =
      Protocol.JSON
          .readerForListOf(Command.class)
          .with(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);

  /** All commands of the line, or none of them if one cannot be read. */
  public List<Command<?>> read(String line) throws CommandException {
    try {
      List<Command<?>> commands = reader.readValue(line);
      if (commands == null || commands.stream().anyMatch(Objects::isNull)) {
        throw new CommandException("expected a command object, not null");
      }
      return commands;
    } catch (JacksonException e) {
      throw new CommandException(describe(e), e);
    }
  }

  /** What is wrong, without the Java names Jackson puts into its messages. */
  private static String describe(JacksonException failure) {
    if (failure instanceof InvalidTypeIdException unknown) {
      return unknown.getTypeId() == null
          ? "missing member \"command\""
          : "unknown command: " + unknown.getTypeId();
    }
    if (failure instanceof UnrecognizedPropertyException unknown) {
      return "unknown member \"" + unknown.getPropertyName() + "\"";
    }
    if (failure instanceof MismatchedInputException mismatch) {
      return describe(mismatch);
    }
    return "not valid JSON: " + failure.getOriginalMessage();
  }

  private static String describe(MismatchedInputException mismatch) {
    String member =
        mismatch.getPath().stream()
            .map(JacksonException.Reference::getPropertyName)
            .filter(Objects::nonNull)
            .collect(Collectors.joining("."));
    if (mismatch.getOriginalMessage().startsWith(MISSING_MEMBER)) {
      return "missing member \"" + member + "\"";
    }
    String expected = "must be " + expected(mismatch.getTargetType());
    return member.isEmpty() ? "a command " + expected : "\"" + member + "\" " + expected;
  }

  private static String expected(@Nullable Class<?> type) {
    if (type == null) {
      return "a JSON object";
    }
    if (type.isEnum()) {
      return oneOf(Arrays.stream(type.getEnumConstants()));
    }
    // the effects are the constants of two enums
    if (type == EffectSwitch.class) {
      return oneOf(EffectSwitch.all().stream());
    }
    return expectedValue(type);
  }

  private static String expectedValue(Class<?> type) {
    if (type == int.class || type == Integer.class || type == long.class) {
      return "a whole number";
    }
    if (type == boolean.class || type == Boolean.class) {
      return "true or false";
    }
    return type == String.class ? "a string" : "a JSON object";
  }

  private static String oneOf(Stream<?> values) {
    return "one of " + values.map(String::valueOf).collect(Collectors.joining(", "));
  }
}
