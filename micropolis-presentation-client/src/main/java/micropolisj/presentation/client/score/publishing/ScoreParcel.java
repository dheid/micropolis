package micropolisj.presentation.client.score.publishing;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.google.common.hash.Hashing;
import com.google.common.io.BaseEncoding;
import com.google.common.io.ByteSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import micropolisj.presentation.client.score.BoardPath;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.keeping.KeptRecord;
import micropolisj.presentation.client.score.profile.ShownProfile;
import org.jspecify.annotations.Nullable;

/**
 * A run as it is sent: exactly the fields of the server ({@code score-server/README.md}).
 *
 * @param id the random UUID of this publication
 * @param key the SHA-256 of the text of the deletion key
 * @param game the version of this game
 * @param board the path of the board
 * @param value the points or weeks
 * @param name the public name as it is sent
 * @param platform {@code desktop} or {@code android}
 * @param country the country, if the player chose one
 * @param group the hash of the code of a group of friends
 * @param moves the record as Base64 with the URL alphabet and without padding
 */
public record ScoreParcel(
    String id,
    String key,
    String game,
    String board,
    int value,
    String name,
    String platform,
    @Nullable String country,
    @Nullable String group,
    String moves)
    implements Packing {

  /** The parcel of a publication of the result, or why there is none. */
  public static Packing pack(
      ScoreEntry entry, KeptRecord record, Sender sender, Submission submission) {
    Optional<NotSent> refusal = NotSent.reasonFor(entry, record, sender.gameVersion());
    if (refusal.isPresent()) {
      return refusal.get();
    }
    ShownProfile profile = sender.profile();
    return new ScoreParcel(
        submission.id(),
        Hashing.sha256().hashString(submission.deletionKey(), UTF_8).toString(),
        sender.gameVersion(),
        BoardPath.write(entry.board()),
        entry.value(),
        profile.name().wireForm(),
        sender.platform().name().toLowerCase(Locale.ROOT),
        profile.country().orElse(null),
        profile.groupHash().orElse(null),
        base64(checkNotNull(record.moves())));
  }

  /** The fields of the form, in the order of {@code score-server/README.md}. */
  Map<String, String> fields() {
    Map<String, String> fields = new LinkedHashMap<>();
    fields.put("protocol", "1");
    fields.put("id", id);
    fields.put("key", key);
    fields.put("game", game);
    fields.put("board", board);
    fields.put("value", Integer.toString(value));
    fields.put("name", name);
    fields.put("platform", platform);
    if (country != null) {
      fields.put("country", country);
    }
    if (group != null) {
      fields.put("group", group);
    }
    fields.put("moves", moves);
    return fields;
  }

  private static String base64(ByteSource moves) {
    try {
      return BaseEncoding.base64Url().omitPadding().encode(moves.read());
    } catch (IOException e) {
      // the moves were read from their file into memory already
      throw new UncheckedIOException(e);
    }
  }
}
