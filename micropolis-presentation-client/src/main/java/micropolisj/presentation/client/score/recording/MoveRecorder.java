package micropolisj.presentation.client.score.recording;

import java.util.Optional;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.evaluation.ScenarioRun;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.move.CloseReason;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.MoveLog;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.replay.Reopening;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.run.CityRun;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.Tuning;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.gameplay.view.CityEventSource;
import org.jspecify.annotations.Nullable;

/**
 * Keeps the log of the moves made in the played city. What the player does is told with {@link
 * #note}, except for the options and for going back in time, which it reads from the city, so that
 * no way of doing them can be forgotten. A city without a run gets no log, and the log of a run
 * that did not begin while the city was watched, one of a loaded file, is closed from the start,
 * because its moves are unknown, until {@link #resume} brings the moves kept with the file. It is
 * used on the thread that changes the city.
 */
public final class MoveRecorder implements CityListener {

  private @Nullable RecordedCity followed;
  private @Nullable MoveLog log;

  /** The options as a replay has them after the moves noted so far. */
  private @Nullable OptionsMove noted;

  /**
   * Watches this city instead of the one before. The same city shown again keeps its log; another
   * one starts its own, which begins now. Options that differ from those a replay founds the city
   * with are its first move.
   *
   * @param events tells when the options changed, and tells the city from others
   * @param run the run of the city
   * @param settings the choices of the player
   * @param time dates the moves in frames
   * @param scenario the scenario that the city plays, if any
   */
  public void follow(
      CityEventSource events,
      CityRun run,
      CitySettings settings,
      SimulationTime time,
      ScenarioRun scenario) {
    if (followed != null) {
      if (followed.events().equals(events)) {
        return;
      }
      followed.events().unsubscribe(this);
    }
    followed = new RecordedCity(events, run, settings, time, scenario.getScenario().orElse(null));
    log = null;
    noted = null;
    Optional<RunState> begun = run.getState();
    if (begun.isPresent()) {
      MoveLog kept = new MoveLog(time::getFrames);
      log = kept;
      if (run.isFoundedHere()) {
        noted = OptionsNotes.founding(begun.orElseThrow());
        optionsChanged();
      } else {
        kept.close(CloseReason.UNKNOWN_CHANGE);
      }
    }
    events.subscribe(this);
  }

  /**
   * Goes on with the log of a saved run, in the city that was just opened from its file and is
   * followed now. A run that is not the one of the city was changed and is not taken, so that the
   * log stays closed. Otherwise chance follows the seed of the reopening from now on.
   *
   * @param saved the run as it was saved with the city file
   * @param reopening the opening of that file
   */
  public void resume(RunRecord saved, Reopening reopening) {
    RecordedCity city = followed;
    if (city == null || !city.run().getState().filter(run -> isRunOf(saved, run)).isPresent()) {
      return;
    }
    MoveLog kept = new MoveLog(city.time()::getFrames, saved.moves(), saved.framesAfter());
    log = kept;
    followed =
        new RecordedCity(city.events(), city.run(), city.settings(), city.time(), saved.scenario());
    city.run().plant(reopening.move().seed());
    noted = OptionsNotes.moveTo(reopening.options());
    kept.note(reopening.move());
    optionsChanged();
  }

  /** Adds a move made just now to the log of the city, if it has one. */
  public void note(PlayerMove move) {
    if (log != null) {
      log.note(move);
    }
  }

  /** The budget for the budget window of the played city, which notes what it changes. */
  public BudgetControl noting(BudgetControl budget) {
    return new NotedBudget(budget, this::note);
  }

  /**
   * The key word of the played city, which is noted each time it is used, before it runs, because
   * the earthquake it can bring comes after it in the log.
   */
  public Runnable notingKeyword(Runnable keyword) {
    return () -> {
      note(new KeywordMove());
      keyword.run();
    };
  }

  /** The log of the watched city, empty for a city without a run. */
  public Optional<MoveLog> getLog() {
    return Optional.ofNullable(log);
  }

  /**
   * All that a replay needs of the run as it stands, empty for a city without one and for a run
   * that can no longer be replayed. A run that lasts longer than a replay follows is closed here.
   */
  public Optional<RunRecord> getRecord() {
    RecordedCity city = followed;
    MoveLog kept = log;
    if (city == null || kept == null) {
      return Optional.empty();
    }
    if (kept.getTotalFrames() > RunReplayer.MAX_FRAMES) {
      kept.close(CloseReason.TOO_LONG);
    }
    // the aid can come from an older file, which changes no funds
    if (city.run().getState().filter(RunState::hasGoneBack).isPresent()) {
      kept.close(CloseReason.WENT_BACK);
    }
    if (kept.getCloseReason().isPresent()) {
      return Optional.empty();
    }
    return city.run()
        .getState()
        .map(run ->
            new RunRecord(
                run.start(),
                run.start() == RunStart.SCENARIO ? city.scenario() : null,
                run.seed(),
                run.id(),
                run.level(),
                run.mode(),
                run.rules(),
                kept.getMoves(),
                kept.getFramesSinceLastMove()));
  }

  @Override
  public void optionsChanged() {
    if (followed == null || log == null) {
      return;
    }
    CityOptions options = followed.settings().getOptions();
    if (!Tuning.DEFAULT.equals(options.tuning())) {
      log.close(CloseReason.UNKNOWN_CHANGE);
    }
    OptionsMove now = OptionsNotes.moveTo(options);
    if (!now.equals(noted)) {
      noted = now;
      note(now);
    }
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // what the city says is no move
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // no move makes a sound
  }

  /**
   * The moves say what the player did about the funds. A city that is brought back to an earlier
   * moment tells of its funds too, and its run then names that aid, which ends the log: the moves
   * no longer lead to the city.
   */
  @Override
  public void fundsChanged() {
    if (followed != null
        && log != null
        && followed.run().getState().filter(RunState::hasGoneBack).isPresent()) {
      log.close(CloseReason.WENT_BACK);
    }
  }

  private static boolean isRunOf(RunRecord saved, RunState run) {
    return saved.start() == run.start()
        && saved.seed() == run.seed()
        && saved.id() == run.id()
        && saved.level() == run.level()
        && saved.mode() == run.mode()
        && saved.rules().equals(run.rules());
  }
}
