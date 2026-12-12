package micropolisj.playtest;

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

  private final @Nullable Path folder;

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

  void result(String json) throws IOException {
    if (folder != null) {
      Files.writeString(folder.resolve(RESULT_FILE), json + "\n");
    }
  }
}
