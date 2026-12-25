package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import micropolisj.presentation.playtest.protocol.Protocol;

/**
 * The file of all entries, which stays with the checker.
 *
 * @param entries all entries, in the order they came in
 * @param statuses what became of the runs of the last weeks
 * @param published the path of each file on the server with the hash of its content, so that only
 *     changed files are written again; an empty hash stands for a file that may or may not be there
 */
record CheckerState(
    @JsonProperty(required = true) List<ListedEntry> entries,
    @JsonProperty(required = true) List<StatusNote> statuses,
    @JsonProperty(required = true) Map<String, String> published) {

  /** The paths that the server takes; a damaged file of entries must not name another. */
  private static final Pattern PATH =
      Pattern.compile("([a-z0-9-]{1,48}/){1,7}[a-z0-9-]{1,48}\\.json");

  CheckerState {
    entries = List.copyOf(entries);
    statuses = List.copyOf(statuses);
    published = Map.copyOf(published);
    checkArgument(published.keySet().stream().allMatch(CheckerState::isPath), "path");
    checkArgument(
        entries.stream().map(ListedEntry::id).collect(Collectors.toSet()).size() == entries.size(),
        "two entries of one id");
  }

  static CheckerState empty() {
    return new CheckerState(List.of(), List.of(), Map.of());
  }

  /**
   * The state of the file.
   *
   * @throws IOException if the file cannot be read
   * @throws tools.jackson.core.JacksonException if it holds no state
   * @throws IllegalArgumentException if it holds {@code null}
   */
  static CheckerState read(Path file) throws IOException {
    return parse(Files.readAllBytes(file));
  }

  static CheckerState parse(byte[] json) {
    return StrictJson.read(json, CheckerState.class);
  }

  byte[] toJson() {
    return Protocol.JSON.writeValueAsBytes(this);
  }

  private static boolean isPath(String path) {
    return PATH.matcher(path).matches();
  }
}
