package micropolisj.presentation.playtest.verify;

import com.google.common.hash.Hashing;
import java.security.PrivateKey;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import micropolisj.presentation.client.score.online.ListContent;
import micropolisj.presentation.client.score.online.ListSignature;
import micropolisj.presentation.playtest.protocol.Protocol;

/**
 * What has to be stored on the server: the files that are not there as they are now, and the paths
 * of those that are no longer wanted.
 *
 * @param files the signed text of each changed file by its path
 * @param removed the paths that the server has to delete
 * @param published what is on the server once everything is stored
 * @param maybePublished what may be on the server while it is being stored
 */
record Publication(
    Map<String, byte[]> files,
    List<String> removed,
    Map<String, String> published,
    Map<String, String> maybePublished) {

  private static final String UNKNOWN = "";

  /**
   * The publication of the files.
   *
   * @param before what is on the server
   * @param wanted the files by their paths, as functions of the time they changed
   */
  static Publication between(
      Map<String, String> before,
      Map<String, Function<Instant, ListContent>> wanted,
      Instant now,
      PrivateKey key) {
    Map<String, byte[]> files = new LinkedHashMap<>();
    Map<String, String> published = new HashMap<>();
    Map<String, String> maybe = new HashMap<>(before);
    wanted.forEach((path, content) -> {
      String hash = hash(content);
      published.put(path, hash);
      if (!hash.equals(before.get(path))) {
        files.put(path, signed(content.apply(now), key));
        maybe.put(path, UNKNOWN);
      }
    });
    List<String> removed =
        before.keySet().stream().filter(path -> !wanted.containsKey(path)).sorted().toList();
    removed.forEach(path -> maybe.put(path, UNKNOWN));
    return new Publication(files, removed, new TreeMap<>(published), new TreeMap<>(maybe));
  }

  private static String hash(Function<Instant, ListContent> content) {
    return Hashing.sha256().hashBytes(json(content.apply(Instant.EPOCH))).toString();
  }

  private static byte[] json(Object value) {
    return Protocol.JSON.writeValueAsBytes(value);
  }

  private static byte[] signed(ListContent content, PrivateKey key) {
    return json(ListSignature.sign(Protocol.JSON.writeValueAsString(content), key));
  }
}
