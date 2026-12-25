package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PublicKey;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.online.ListPage;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.ListSignature;
import micropolisj.presentation.client.score.online.ListSummary;
import micropolisj.presentation.client.score.online.RunStatus;
import tools.jackson.databind.json.JsonMapper;

/** What one run of the checker wrote, read as the game reads it: only if the signature is right. */
record Lists(Path out, int status, PublicKey key) {

  Optional<ListSummary> summary(String list) {
    return read(list + "/summary.json", ListSummary.class);
  }

  List<ListRow> rows(String list, int page) {
    return read(list + "/page-" + page + ".json", ListPage.class)
        .map(ListPage::entries)
        .orElse(List.of());
  }

  Optional<RunStatus> statusOf(String id) {
    return read("status/" + id + ".json", RunStatus.class);
  }

  /** The paths of the written lists, in order. */
  List<String> written() {
    Path lists = out.resolve("lists");
    if (!Files.isDirectory(lists)) {
      return List.of();
    }
    try (Stream<Path> files = Files.walk(lists)) {
      return files
          .filter(Files::isRegularFile)
          .map(file -> lists.relativize(file).toString().replace('\\', '/'))
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  List<String> done() {
    return strings("done.json");
  }

  List<String> removed() {
    return strings("remove.json");
  }

  private List<String> strings(String file) {
    Path path = out.resolve(file);
    if (!Files.exists(path)) {
      return List.of("no " + file);
    }
    try {
      return List.of(JsonMapper.shared().readValue(Files.readAllBytes(path), String[].class));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private <T> Optional<T> read(String path, Class<T> type) {
    Path file = out.resolve("lists").resolve(path);
    if (!Files.exists(file)) {
      return Optional.empty();
    }
    try {
      return ListSignature.open(Files.readAllBytes(file), path, List.of(key))
          .map(content -> JsonMapper.shared().readValue(content.getBytes(UTF_8), type));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
