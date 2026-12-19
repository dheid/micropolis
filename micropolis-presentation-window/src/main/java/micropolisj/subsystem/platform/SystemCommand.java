package micropolisj.subsystem.platform;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/** Runs a program of the system and gets what it prints, or nothing if it fails. */
final class SystemCommand implements Function<List<String>, String> {
  private static final System.Logger LOG = System.getLogger(SystemCommand.class.getName());

  private static final int TIMEOUT_SECONDS = 5;

  @Override
  public String apply(List<String> command) {
    try {
      Process program =
          new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start();
      try (InputStream output = program.getInputStream()) {
        // the few lines of the programs asked here fit into the pipe, so they end without a reader
        program.onExit().orTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS).join();
        return program.exitValue() == 0 ? new String(output.readAllBytes(), UTF_8) : "";
      } catch (CompletionException e) {
        LOG.log(System.Logger.Level.DEBUG, "No answer in time from " + command, e);
        program.destroyForcibly();
        return "";
      }
    } catch (IOException e) {
      // a system without the program says nothing
      LOG.log(System.Logger.Level.DEBUG, "Cannot run " + command, e);
      return "";
    }
  }
}
