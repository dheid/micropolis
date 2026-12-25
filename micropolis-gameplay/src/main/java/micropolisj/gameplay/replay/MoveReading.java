package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.collect.ImmutableMap;
import java.nio.ByteBuffer;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.move.CaptureMove;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.RedoMove;
import micropolisj.gameplay.move.ReloadMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.move.UndoMove;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;

/** Reads single moves and the values that moves and the start of a run share. */
@RequiredArgsConstructor
final class MoveReading {

  private static final Map<Integer, Function<MoveReading, PlayerMove>> KINDS =
      ImmutableMap.<Integer, Function<MoveReading, PlayerMove>>builder()
          .put(MoveCodes.TOOL, MoveReading::stroke)
          .put(MoveCodes.UNDO, reading -> new UndoMove())
          .put(MoveCodes.REDO, reading -> new RedoMove())
          .put(MoveCodes.OPTIONS, MoveReading::options)
          .put(MoveCodes.RATES, MoveReading::rates)
          .put(MoveCodes.LOAN, reading -> new LoanMove(reading.whole()))
          .put(MoveCodes.DISASTER, MoveReading::disaster)
          .put(MoveCodes.KEYWORD, reading -> new KeywordMove())
          .put(MoveCodes.CAPTURE, reading -> new CaptureMove())
          .put(MoveCodes.DISASTER_CAPTURE, reading -> new DisasterCaptureMove())
          .put(MoveCodes.RELOAD, MoveReading::reload)
          .buildOrThrow();

  private final ByteBuffer content;

  PlayerMove move() {
    int kind = content.get();
    Function<MoveReading, PlayerMove> reading = KINDS.get(kind);
    if (reading == null) {
      throw new IllegalArgumentException("unknown kind of move: " + kind);
    }
    return reading.apply(this);
  }

  GameMode mode() {
    int code = content.get();
    GameMode mode = GameMode.ofCode(code);
    checkArgument(mode.getCode() == code, "unknown mode: %s", code);
    return mode;
  }

  Set<CityRule> rules() {
    long bits = content.getLong();
    Set<CityRule> rules = EnumSet.noneOf(CityRule.class);
    long left = bits;
    for (CityRule rule : EnumSet.allOf(CityRule.class)) {
      if ((bits & 1L << rule.getBit()) != 0) {
        rules.add(rule);
        left &= ~(1L << rule.getBit());
      }
    }
    checkArgument(left == 0, "unknown rules: %s", left);
    return rules;
  }

  private ToolMove stroke() {
    int code = content.get();
    int startX = whole();
    int startY = whole();
    int endX = Math.toIntExact(startX + (long) whole());
    int endY = Math.toIntExact(startY + (long) whole());
    return new ToolMove(
        MoveCodes.valueOf(MoveCodes.TOOLS, code), startX, startY, endX, endY, flag());
  }

  private OptionsMove options() {
    return new OptionsMove(
        flag(),
        flag(),
        flag(),
        MoveCodes.valueOf(MoveCodes.SPEEDS, content.get()),
        flag(),
        content.get(),
        mode(),
        rules());
  }

  private RatesMove rates() {
    return new RatesMove(whole(), content.getDouble(), content.getDouble(), content.getDouble());
  }

  private DisasterMove disaster() {
    return new DisasterMove(MoveCodes.valueOf(MoveCodes.DISASTERS, content.get()));
  }

  private ReloadMove reload() {
    long seed = content.getLong();
    byte[] hash = new byte[MoveCodes.HASH_BYTES];
    content.get(hash);
    return new ReloadMove(seed, HexFormat.of().formatHex(hash));
  }

  private boolean flag() {
    int value = content.get();
    checkArgument(value == 0 || value == 1, "neither yes nor no: %s", value);
    return value == 1;
  }

  private int whole() {
    return Math.toIntExact(Numbers.signed(Numbers.read(content)));
  }
}
