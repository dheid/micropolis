package micropolisj.presentation.mcp;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * One long-lived {@code Playtest} process: one JSON Lines command in, one flushed answer line out.
 * A dead process is started again on the next {@link #send(String)}.
 */
@RequiredArgsConstructor
public final class PlaytestBridge implements AutoCloseable {

  private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
  private static final int MAX_STEPS = 10_000_000;
  private static final int MAX_COMMANDS = 100_000;

  private final Duration timeout;
  private final ReentrantLock lock = new ReentrantLock();

  @Nullable private Process process;
  @Nullable private Channel channel;

  public PlaytestBridge() {
    this(DEFAULT_TIMEOUT);
  }

  /** Sends one command and returns its answer line. */
  public String send(String command) {
    lock.lock();
    try {
      Channel channel = startIfNeeded();
      try {
        channel.stdin().println(command);
        channel.stdin().flush();
        return readAnswer(channel);
      } catch (IOException | InterruptedException e) {
        destroy();
        throw new IllegalStateException("Playtest process failed for command " + command, e);
      }
    } finally {
      lock.unlock();
    }
  }

  @Override
  public void close() {
    lock.lock();
    try {
      destroy();
    } finally {
      lock.unlock();
    }
  }

  private Channel startIfNeeded() {
    if (process != null && process.isAlive() && channel != null) {
      return channel;
    }
    destroy();
    try {
      ProcessBuilder builder =
          new ProcessBuilder(
              javaExecutable(),
              "-cp",
              System.getProperty("java.class.path"),
              "micropolisj.presentation.playtest.Playtest",
              "--max-steps",
              String.valueOf(MAX_STEPS),
              "--max-commands",
              String.valueOf(MAX_COMMANDS));
      builder.redirectError(ProcessBuilder.Redirect.INHERIT);
      process = builder.start();
      channel =
          new Channel(
              new PrintWriter(process.getOutputStream(), true, UTF_8),
              new BufferedReader(new InputStreamReader(process.getInputStream(), UTF_8)));
      return channel;
    } catch (IOException e) {
      throw new IllegalStateException("Cannot start Playtest process", e);
    }
  }

  // a timeout needs a reader thread: readLine blocks until the child answers
  @SuppressWarnings("PMD.DoNotUseThreads")
  private String readAnswer(Channel channel) throws IOException, InterruptedException {
    AtomicReference<String> line = new AtomicReference<>();
    AtomicReference<IOException> failure = new AtomicReference<>();
    Thread reader =
        new Thread(() -> {
          try {
            line.set(channel.stdout().readLine());
          } catch (IOException e) {
            failure.set(e);
          }
        });
    reader.setDaemon(true);
    reader.start();
    reader.join(timeout.toMillis());
    if (reader.isAlive()) {
      reader.interrupt();
      throw new IOException("Playtest process did not answer within " + timeout);
    }
    if (failure.get() != null) {
      throw failure.get();
    }
    if (line.get() == null) {
      throw new IOException("Playtest process ended without an answer");
    }
    return line.get();
  }

  @SuppressWarnings("PMD.DoNotUseThreads") // restoring the interrupt flag after waitFor
  private void destroy() {
    if (channel != null) {
      channel.stdin().close();
      try {
        channel.stdout().close();
      } catch (IOException ignored) {
        // the process is being destroyed anyway
      }
    }
    if (process != null) {
      process.destroyForcibly();
      try {
        process.waitFor(1, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      process = null;
    }
    channel = null;
  }

  private static String javaExecutable() {
    boolean windows = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
    return Path.of(System.getProperty("java.home"), "bin", windows ? "java.exe" : "java")
        .toString();
  }
}
