package micropolisj.gameplay.replay;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;
import java.util.function.Consumer;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.event.MicropolisMessage;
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
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.tool.ToolHistory;

/** The city of a replay, which makes the moves of the player as the game did. */
final class ReplayedCity {

  private final MoveQueue moves;

  /** Hears of the city of the replay, also of one opened again. */
  private final Consumer<City> watcher;

  @Getter private City city;

  /** The frames run since the start, through every reload. */
  @Getter private long frame;

  private final ResultNotes notes = new ResultNotes();

  private ToolHistory strokes = new ToolHistory(ToolHistory.UNDO_LIMIT);

  ReplayedCity(City city, MoveQueue moves, Consumer<City> watcher) {
    this.city = city;
    this.moves = moves;
    this.watcher = watcher;
    watch();
  }

  ReplayResult result() {
    return notes.result(run(), ReplayForm.sha256Of(city));
  }

  void animate() {
    frame++;
    city.getSimulation().step().animate();
    notes.ranOn(run());
  }

  void apply(PlayerMove move) throws ReplayException {
    switch (move) {
      case ToolMove stroke -> MoveEffects.stroke(city, strokes, stroke);
      case UndoMove ignored -> strokes.undo(city.getToolTarget());
      case RedoMove ignored -> strokes.redo(city.getToolTarget());
      case OptionsMove options -> MoveEffects.options(city.getSettings(), options);
      case RatesMove rates -> MoveEffects.rates(city.getBudget(), rates);
      case LoanMove loan -> MoveEffects.loan(city.getBudget(), loan);
      case DisasterMove disaster -> MoveEffects.disaster(city.getDisasters(), disaster);
      case KeywordMove ignored -> city.getFundCheat().run();
      case CaptureMove ignored -> capture();
      case ReloadMove reload -> reload(reload);
      case DisasterCaptureMove ignored -> throw diverged("no disaster came");
    }
    notes.ranOn(run());
  }

  private void capture() {
    city.getStorage().getCheckpoints().capture();
  }

  private void reload(ReloadMove move) throws ReplayException {
    City opened = new City(new Random(0));
    try {
      opened.getStorage().open(new ByteArrayInputStream(ReplayForm.bytesOf(city)));
    } catch (IOException e) {
      throw new ReplayException(ReplayProblem.FAILED, "cannot open the city again", e);
    }
    if (!move.equals(ReloadMove.opening(move.seed(), ReplayForm.bytesOf(opened)))) {
      throw diverged("another city was opened");
    }
    opened.getRun().setState(city.getRun().getState().orElse(null));
    opened.getRun().plant(move.seed());
    city = opened;
    strokes = new ToolHistory(ToolHistory.UNDO_LIMIT);
    watch();
  }

  private RunState run() {
    return city.getRun().getState().orElseThrow();
  }

  private ReplayException diverged(String what) {
    return new ReplayException(ReplayProblem.DIVERGED, what + " at frame " + frame);
  }

  private void watch() {
    city.getCityEvents().subscribe(new ReplayWatch(this::captureBeforeDisaster, this::noteMessage));
    watcher.accept(city);
  }

  /** A capture before a disaster happens while the disaster comes, so it is made then. */
  private void captureBeforeDisaster() {
    if (moves.hasNext()
        && moves.peek() instanceof DisasterCaptureMove
        && moves.nextFrame() == frame) {
      moves.take();
      capture();
    }
  }

  private void noteMessage(MicropolisMessage message) {
    CityEval evaluation = city.getEvaluation();
    notes.heard(
        message,
        run(),
        city.getSimulation().time().getCityTime(),
        new RunYear(evaluation.getCityPop(), evaluation.getCityScore()).points());
  }
}
