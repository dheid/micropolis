package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.google.common.hash.Hashing;
import java.util.Base64;
import java.util.Locale;
import lombok.With;
import org.jspecify.annotations.Nullable;

/** A submission as the server stores it. */
@With
record Arrival(
    String id,
    String board,
    int value,
    String day,
    String platform,
    @Nullable String country,
    @Nullable String group,
    String game,
    String secret,
    String moves) {

  static final String SECRET = "a".repeat(64);

  static final String TEN_YEARS = "after-10-years/none/modern/medium";

  static String idOf(int number) {
    return String.format(Locale.ROOT, "00000000-0000-0000-0000-%012d", number);
  }

  static Arrival of10Years(int number, int value) {
    return new Arrival(
        idOf(number),
        TEN_YEARS,
        value,
        "2027-01-05",
        "desktop",
        /* country= */ null,
        /* group= */ null,
        "3.11.0",
        SECRET,
        movesOf(number));
  }

  /** A record of its own for each number. */
  private static String movesOf(int number) {
    return Base64.getUrlEncoder().withoutPadding().encodeToString(idOf(number).getBytes(UTF_8));
  }

  static String sha256(String text) {
    return Hashing.sha256().hashString(text, UTF_8).toString();
  }

  String json() {
    return "{\"id\":\""
        + id
        + "\",\"key\":\""
        + sha256(secret)
        + "\",\"game\":\""
        + game
        + "\",\"board\":\""
        + board
        + "\",\"value\":"
        + value
        + ",\"name\":\"12-63-4821\",\"platform\":\""
        + platform
        + "\""
        + member("country", country)
        + member("group", group)
        + ",\"day\":\""
        + day
        + "\",\"moves\":\""
        + moves
        + "\"}";
  }

  private static String member(String name, @Nullable String text) {
    return text == null ? "" : ",\"" + name + "\":\"" + text + "\"";
  }
}
