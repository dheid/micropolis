package micropolisj.presentation.client.score.challenge;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.base.Ascii;
import com.google.common.base.CharMatcher;
import com.google.common.base.Splitter;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Optional;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.CheckedBase32;
import micropolisj.presentation.client.score.ScoreCategory;

/**
 * A challenge to a friend: the start of a run on an ordinary map and the result that the sender
 * claims, which the code cannot prove. It holds no name, date or anything about the computer.
 *
 * <p>The text is {@code MPC1-} and five groups of five characters of {@link CheckedBase32}: the
 * seed (8 bytes), the level, the mode and the category (1 byte each) and the target (4 bytes).
 *
 * @param seed the seed of the city
 * @param level the difficulty at the start
 * @param mode the mode at the start; the friend plays with its starting rules
 * @param category what is compared, one that an ordinary map plays
 * @param target the points or weeks to beat
 */
public record ChallengeCode(
    long seed, int level, GameMode mode, ScoreCategory category, int target) {

  private static final String PREFIX = "MPC";

  private static final char VERSION = '1';

  private static final int MAX_LENGTH = 100;

  private static final int DATA_BYTES = 15;

  private static final int GROUP_LENGTH = 5;

  private static final CharMatcher SEPARATORS = CharMatcher.whitespace().or(CharMatcher.is('-'));

  /** Refuses values that no challenge has. */
  public ChallengeCode {
    checkNotNull(mode);
    checkArgument(GameLevel.isValid(level), "unknown game level: %s", level);
    checkArgument(
        ChallengeCategory.ofCategory(category).isPresent(),
        "no code for the category %s",
        category);
    checkArgument(target >= 0, "negative target: %s", target);
  }

  /**
   * The challenge of a run of the player, or empty if a friend cannot play it: a run with aids, a
   * scenario or a category that no ordinary map plays.
   */
  public static Optional<ChallengeCode> fromRun(
      RunState run, boolean aided, ScoreCategory category, int target) {
    if (aided
        || run.start() == RunStart.SCENARIO
        || ChallengeCategory.ofCategory(category).isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(new ChallengeCode(run.seed(), run.level(), run.mode(), category, target));
  }

  /** The text to send. */
  public String write() {
    byte[] data =
        ByteBuffer.allocate(DATA_BYTES)
            .putLong(seed)
            .put((byte) level)
            .put((byte) mode.getCode())
            .put((byte) ChallengeCategory.ofCategory(category).orElseThrow().getNumber())
            .putInt(target)
            .array();
    return PREFIX
        + VERSION
        + "-"
        + String.join("-", Splitter.fixedLength(GROUP_LENGTH).split(CheckedBase32.write(data)));
  }

  /**
   * Reads a code of somebody else, in upper or lower case; spaces and hyphens do not count.
   *
   * @throws ChallengeCodeException with the reason why the text is no challenge to play
   */
  public static ChallengeCode read(String text) throws ChallengeCodeException {
    ByteBuffer data = ByteBuffer.wrap(dataOf(text));
    long seed = data.getLong();
    int level = data.get();
    int modeCode = data.get();
    Optional<ChallengeCategory> category = ChallengeCategory.ofNumber(data.get());
    int target = data.getInt();
    Optional<GameMode> mode =
        Arrays.stream(GameMode.values()).filter(known -> known.getCode() == modeCode).findFirst();
    if (!GameLevel.isValid(level) || mode.isEmpty() || category.isEmpty()) {
      throw new ChallengeCodeException(ChallengeCodeProblem.NEWER_GAME);
    }
    if (target < 0) {
      throw new ChallengeCodeException(ChallengeCodeProblem.NOT_A_CODE);
    }
    return new ChallengeCode(
        seed, level, mode.orElseThrow(), category.orElseThrow().getCategory(), target);
  }

  private static byte[] dataOf(String text) throws ChallengeCodeException {
    String code = text.length() > MAX_LENGTH ? "" : Ascii.toUpperCase(SEPARATORS.removeFrom(text));
    if (!code.startsWith(PREFIX)) {
      throw new ChallengeCodeException(ChallengeCodeProblem.NOT_A_CODE);
    }
    return dataAfterPrefix(code.substring(PREFIX.length()));
  }

  /** The data of a code after its prefix: the version and the characters. */
  private static byte[] dataAfterPrefix(String rest) throws ChallengeCodeException {
    char version = rest.isEmpty() ? VERSION : rest.charAt(0);
    // there was never a version 0
    if (version > VERSION && version <= '9') {
      throw new ChallengeCodeException(ChallengeCodeProblem.NEWER_GAME);
    }
    Optional<byte[]> data =
        version == VERSION && !rest.isEmpty()
            ? CheckedBase32.read(rest.substring(1))
            : Optional.empty();
    return data.filter(bytes -> bytes.length == DATA_BYTES)
        .orElseThrow(() -> new ChallengeCodeException(ChallengeCodeProblem.TYPING_MISTAKE));
  }
}
