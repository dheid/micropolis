package micropolisj.presentation.playtest.report;

import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.input.PortableCommands;
import org.jspecify.annotations.Nullable;

/**
 * Keeps what replays a session and what it found. Without a folder nothing is written. Every
 * command is written before it runs, so that even a crash of the virtual machine leaves it behind.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReportFolder {

  static final String COMMANDS_FILE = "commands.jsonl";
  static final String FINDINGS_FILE = "findings.json";
  static final String SESSION_FILE = "session.json";

  private final @Nullable Path folder;
  private final PortableCommands portable = new PortableCommands();

  /** What the folder tells about the session and its findings. */
  @Getter private final ReportSummary summary = new ReportSummary(this);

  public static ReportFolder none() {
    return new ReportFolder(null);
  }

  /** A folder for a new session, which starts without commands. */
  public static ReportFolder open(@Nullable Path folder) throws IOException {
    if (folder != null) {
      Files.createDirectories(folder);
      Files.writeString(folder.resolve(COMMANDS_FILE), "");
    }
    return new ReportFolder(folder);
  }

  /** The folder of a finished session, to add to it. */
  static ReportFolder existing(Path folder) {
    return new ReportFolder(folder);
  }

  /** The name of the folder, without where it is. */
  public @Nullable String name() {
    Path name = folder == null ? null : folder.toAbsolutePath().normalize().getFileName();
    return name == null ? null : name.toString();
  }

  /** Whether there is a folder to keep files in. */
  public boolean isKept() {
    return folder != null;
  }

  public void command(String command) throws IOException {
    if (folder != null) {
      Files.writeString(
          folder.resolve(COMMANDS_FILE),
          portable.line(command) + "\n",
          StandardCharsets.UTF_8,
          StandardOpenOption.APPEND);
    }
  }

  /** Copies a loaded city into the folder, under the name the commands use for it. */
  public void copy(String file) throws IOException {
    if (folder != null) {
      Files.copy(
          Path.of(file), folder.resolve(portable.name(file)), StandardCopyOption.REPLACE_EXISTING);
    }
  }

  /** Writes a text file, or replaces it. */
  public void write(String name, String content) throws IOException {
    if (folder != null) {
      Files.writeString(folder.resolve(name), content);
    }
  }

  /** Where a file of this name is kept, for another program to write it. */
  public Path file(String name) {
    checkState(folder != null, "no report folder");
    return folder.resolve(name);
  }

  /** Keeps a city or a picture and returns where. */
  public Path keep(String name, byte[] content) throws IOException {
    checkState(folder != null, "no report folder");
    return Files.write(folder.resolve(name), content);
  }
}
