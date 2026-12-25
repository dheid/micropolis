package micropolisj.gameplay.replay;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HexFormat;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.move.CaptureMove;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.RedoMove;
import micropolisj.gameplay.move.ReloadMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.move.UndoMove;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.CityRule;

/** Writes the content of a run, the counterpart of {@link RunReading}. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class RunWriting {

  private final DataOutputStream out;

  static byte[] bytesOf(SavedRun saved) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (DataOutputStream out = new DataOutputStream(bytes)) {
      new RunWriting(out).write(saved);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return bytes.toByteArray();
  }

  private void write(SavedRun saved) throws IOException {
    RunRecord run = saved.run();
    out.writeByte(MoveCodes.FORMAT);
    number(saved.simulation());
    number(run.start().getNumber());
    Scenario scenario = run.scenario();
    out.writeByte(scenario == null ? 0 : scenario.getClassicId());
    out.writeLong(run.seed());
    out.writeLong(run.id());
    out.writeByte(run.level());
    out.writeByte(run.mode().getCode());
    rules(run.rules());
    number(run.framesAfter());
    number(run.moves().size());
    for (LoggedMove logged : run.moves()) {
      number(logged.framesSince());
      move(logged.move());
    }
  }

  private void move(PlayerMove move) throws IOException {
    switch (move) {
      case ToolMove stroke -> stroke(stroke);
      case UndoMove ignored -> out.writeByte(MoveCodes.UNDO);
      case RedoMove ignored -> out.writeByte(MoveCodes.REDO);
      case OptionsMove options -> options(options);
      case RatesMove rates -> rates(rates);
      case LoanMove loan -> {
        out.writeByte(MoveCodes.LOAN);
        signed(loan.amount());
      }
      case DisasterMove disaster -> {
        out.writeByte(MoveCodes.DISASTER);
        out.writeByte(MoveCodes.codeOf(MoveCodes.DISASTERS, disaster.disaster()));
      }
      case KeywordMove ignored -> out.writeByte(MoveCodes.KEYWORD);
      case CaptureMove ignored -> out.writeByte(MoveCodes.CAPTURE);
      case DisasterCaptureMove ignored -> out.writeByte(MoveCodes.DISASTER_CAPTURE);
      case ReloadMove reload -> {
        out.writeByte(MoveCodes.RELOAD);
        out.writeLong(reload.seed());
        out.write(HexFormat.of().parseHex(reload.citySha256()));
      }
    }
  }

  /** The end is written as the way from the start, which is short for most strokes. */
  private void stroke(ToolMove stroke) throws IOException {
    out.writeByte(MoveCodes.TOOL);
    out.writeByte(MoveCodes.codeOf(MoveCodes.TOOLS, stroke.tool()));
    signed(stroke.startX());
    signed(stroke.startY());
    signed((long) stroke.endX() - stroke.startX());
    signed((long) stroke.endY() - stroke.startY());
    out.writeBoolean(stroke.straight());
  }

  private void options(OptionsMove options) throws IOException {
    out.writeByte(MoveCodes.OPTIONS);
    out.writeBoolean(options.autoBulldoze());
    out.writeBoolean(options.autoBudget());
    out.writeBoolean(options.autoGo());
    out.writeByte(MoveCodes.codeOf(MoveCodes.SPEEDS, options.speed()));
    out.writeBoolean(options.noDisasters());
    out.writeByte(options.gameLevel());
    out.writeByte(options.mode().getCode());
    rules(options.rules());
  }

  private void rates(RatesMove rates) throws IOException {
    out.writeByte(MoveCodes.RATES);
    signed(rates.taxRate());
    out.writeDouble(rates.road());
    out.writeDouble(rates.police());
    out.writeDouble(rates.fire());
  }

  private void rules(Set<CityRule> rules) throws IOException {
    long bits = 0;
    for (CityRule rule : rules) {
      bits |= 1L << rule.getBit();
    }
    out.writeLong(bits);
  }

  /** A number that may be negative, the small ones of either sign in few bytes. */
  private void signed(long value) throws IOException {
    number((value << 1) ^ (value >> 63));
  }

  /** Seven bits to a byte, the lowest first; the highest bit of a byte says that more follow. */
  private void number(long value) throws IOException {
    long left = value;
    while ((left & ~0x7FL) != 0) {
      out.writeByte((int) (left & 0x7F) | 0x80);
      left >>>= 7;
    }
    out.writeByte((int) left);
  }
}
