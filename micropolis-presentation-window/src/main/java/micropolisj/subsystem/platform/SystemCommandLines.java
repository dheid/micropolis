package micropolisj.subsystem.platform;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Runs a program of the system that goes on running and gets its lines as they come, or none if it
 * cannot run. The program ends with the stream or with the game.
 */
final class SystemCommandLines implements Function<List<String>, Stream<String>> {
  private static final System.Logger LOG = System.getLogger(SystemCommandLines.class.getName());

  @Override
  @SuppressWarnings("PMD.DoNotUseThreads") // a shutdown hook of the JDK can only be a Thread
  public Stream<String> apply(List<String> command) {
    try {
      Process program =
          new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start();
      // the handle leaves the output open, so the reader sees its end instead of an error
      Runtime.getRuntime().addShutdownHook(new Thread(program.toHandle()::destroy));
      return program.inputReader(UTF_8).lines().onClose(program::destroy);
    } catch (IOException e) {
      // a system without the program says nothing
      LOG.log(System.Logger.Level.DEBUG, "Cannot run " + command, e);
      return Stream.empty();
    }
  }
}
