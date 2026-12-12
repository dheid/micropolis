package micropolisj.playtest;

import static com.google.common.base.Preconditions.checkState;

import com.google.common.base.Throwables;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * Keeps what replays a session and what it found. Without a folder nothing is written. Every
 * command is written before it runs, so that even a crash of the virtual machine leaves it behind.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class ReportFolder {

  private static final String COMMANDS_FILE = "commands.jsonl";
  private static final String RESULT_FILE = "result.json";
  private static final String FINDINGS_FILE = "findings.json";
  private static final String TRACE_FILE = "crash.txt";

  private final @Nullable Path folder;

  static ReportFolder none() {
    return new ReportFolder(null);
  }

  static ReportFolder open(@Nullable Path folder) throws IOException {
    if (folder != null) {
      Files.createDirectories(folder);
      Files.writeString(folder.resolve(COMMANDS_FILE), "");
    }
    return new ReportFolder(folder);
  }

  @Nullable String name() {
    return folder == null ? null : folder.toString();
  }

  void command(String command) throws IOException {
    if (folder != null) {
      Files.writeString(
          folder.resolve(COMMANDS_FILE),
          command + "\n",
          StandardCharsets.UTF_8,
          StandardOpenOption.APPEND);
    }
  }

  /** Replaces the list of all findings, so that it is there even if the session dies. */
  void findings(String json) throws IOException {
    if (folder != null) {
      Files.writeString(folder.resolve(FINDINGS_FILE), json + "\n");
    }
  }

  /** Whether there is a folder to keep files in. */
  boolean isKept() {
    return folder != null;
  }

  /** Keeps a picture and returns its path. */
  String picture(String name, byte[] png) throws IOException {
    checkState(folder != null, "no report folder");
    return Files.write(folder.resolve(name), png).toString();
  }

  /** The name of a file in the folder, as findings name their files. */
  static String fileName(String path) {
    return String.valueOf(Path.of(path).getFileName());
  }

  /** Keeps the stack trace of a crash and returns the name of its file, null without a folder. */
  @Nullable String trace(Throwable failure) throws IOException {
    if (folder == null) {
      return null;
    }
    Files.writeString(folder.resolve(TRACE_FILE), Throwables.getStackTraceAsString(failure));
    return TRACE_FILE;
  }

  void result(String json) throws IOException {
    if (folder != null) {
      Files.writeString(folder.resolve(RESULT_FILE), json + "\n");
    }
  }
}
