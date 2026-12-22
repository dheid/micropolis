package micropolisj.presentation.playtest;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/** An ffmpeg that only counts what it is given. */
final class FakeFfmpeg extends Process {

  private final ByteArrayOutputStream input = new ByteArrayOutputStream();

  @Getter(AccessLevel.PACKAGE)
  private List<String> command = List.of();

  @Setter(AccessLevel.PACKAGE)
  private int exitCode;

  private boolean running = true;

  Process start(List<String> started) {
    command = List.copyOf(started);
    return this;
  }

  int received() {
    return input.size();
  }

  @Override
  public OutputStream getOutputStream() {
    return input;
  }

  @Override
  public InputStream getInputStream() {
    return new ByteArrayInputStream(new byte[0]);
  }

  @Override
  public InputStream getErrorStream() {
    return new ByteArrayInputStream(new byte[0]);
  }

  @Override
  public int waitFor() {
    running = false;
    return exitCode;
  }

  @Override
  public int exitValue() {
    if (running) {
      throw new IllegalThreadStateException();
    }
    return exitCode;
  }

  @Override
  public void destroy() {
    running = false;
  }
}
