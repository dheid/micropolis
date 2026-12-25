package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.presentation.client.score.online.RefusalReason;

/** A folder of submitted runs as the checker is given it. */
@RequiredArgsConstructor
final class Submissions {

  static final String FIRST = "11111111-1111-1111-1111-111111111111";

  static final String SECOND = "22222222-2222-2222-2222-222222222222";

  private final Path folder;

  static String board(String category, String subject, String level, boolean aided) {
    return "{\"category\":\""
        + category
        + "\",\"subject\":\""
        + subject
        + "\",\"mode\":\"MODERN\",\"level\":\""
        + level
        + "\",\"aided\":"
        + aided
        + "}";
  }

  static String tenYears(int value) {
    return submission(board("AFTER_10_YEARS", "", "EASY", /* aided= */ false), value);
  }

  static String submission(String board, int value) {
    return "{\"board\":" + board + ",\"value\":" + value + "}";
  }

  void add(String id, String json, RunRecord record) throws IOException {
    add(id, json, MoveCodec.encode(new SavedRun(SimulationVersion.CURRENT, record)));
  }

  void add(String id, String json, byte[] moves) throws IOException {
    Files.writeString(folder.resolve(id + ".json"), json, UTF_8);
    Files.write(folder.resolve(id + ".moves"), moves);
  }

  /** Runs the check with a clock that takes five milliseconds for each question. */
  int runCheck(String... options) {
    String[] args = new String[options.length + 1];
    System.arraycopy(options, 0, args, 0, options.length);
    args[options.length] = folder.toString();
    return VerifyRuns.run(args, new TickingClock(Duration.ofMillis(5)));
  }

  /** The verdict file, or an empty string if there is none. */
  String verdict(String id) throws IOException {
    Path file = folder.resolve(id + ".verdict.json");
    return Files.exists(file) ? Files.readString(file, UTF_8) : "";
  }

  static String refusal(RefusalReason reason) {
    return "{\"accepted\":false,\"reason\":\"" + reason + "\"}";
  }
}
