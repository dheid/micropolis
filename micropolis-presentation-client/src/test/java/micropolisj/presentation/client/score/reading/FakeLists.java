package micropolisj.presentation.client.score.reading;

import static com.google.common.base.Preconditions.checkNotNull;

import java.security.KeyPair;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.score.online.ListContent;
import micropolisj.presentation.client.score.online.ListPage;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.ListSignature;
import micropolisj.presentation.client.score.online.ListSummary;
import micropolisj.presentation.client.score.online.PageRange;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.json.JsonMapper;

/** A server of the lists in memory, which counts what it is asked. */
final class FakeLists implements ListSource {

  static final String FOLDER = "after-10-years/none/modern/medium/all/everyone";

  @Getter private final List<String> asked = new ArrayList<>();
  private final Map<String, byte[]> files = new HashMap<>();

  /** Why nothing can be read, {@code null} while the server answers. */
  @Setter private @Nullable ListProblem problem;

  @Setter private Instant updated = SteppingClock.START;

  @Getter private final KeyPair keys = FakeEntries.pair();

  @Override
  public ListAnswer fetch(String path) {
    asked.add(path);
    if (problem != null) {
      return ListAnswer.failed(problem);
    }
    byte[] file = files.get(path);
    return file == null ? ListAnswer.missing() : ListAnswer.found(file);
  }

  /** Stores the list with these values, the best first, as the checker does. */
  void publish(int... values) {
    publish(FOLDER, values);
  }

  void publish(String folder, int... values) {
    List<PageRange> pages =
        IntStream.range(0, Math.ceilDiv(values.length, 100))
            .mapToObj(number -> publishPage(folder, number, values))
            .toList();
    List<Integer> percentiles =
        values.length == 0
            ? List.of()
            : IntStream.rangeClosed(0, 100)
                .map(p -> values[Math.max(1, (p * values.length + 99) / 100) - 1])
                .boxed()
                .toList();
    store(new ListSummary(folder + "/summary.json", updated, values.length, percentiles, pages));
  }

  private PageRange publishPage(String folder, int number, int... values) {
    int from = number * 100;
    int to = Math.min(from + 100, values.length);
    String page = folder + "/page-" + (number + 1) + ".json";
    List<ListRow> rows =
        IntStream.range(from, to)
            .mapToObj(index -> FakeEntries.row(index + 1, values[index]))
            .toList();
    store(new ListPage(page, updated, rows));
    return new PageRange(values[from], values[to - 1]);
  }

  /** Takes a file away, as the checker does with a list that got empty. */
  void remove(String path) {
    files.remove(path);
  }

  /** Spoils a file without signing it anew. */
  void damage(String path) {
    files.put(path, new byte[] {'{'});
  }

  void copy(String from, String to) {
    files.put(to, checkNotNull(files.get(from)).clone());
  }

  private void store(ListContent content) {
    String json = JsonMapper.shared().writeValueAsString(content);
    files.put(
        content.path(),
        JsonMapper.shared().writeValueAsBytes(ListSignature.sign(json, keys.getPrivate())));
  }
}
