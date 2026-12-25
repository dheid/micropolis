package micropolisj.presentation.playtest.verify;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Optional;
import java.util.Random;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.replay.ReplayForm;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.presentation.client.score.recording.MoveRecorder;

/**
 * A city played the way the game plays it: the {@link PlayerHand} acts on it, and a {@link
 * MoveRecorder} notes the moves. A reload is made as a saved file is opened again, so the recorder
 * goes on with the moves of the run.
 */
final class PlayedCity {

  /** The most frames that a year may take to close after the frames of the years before. */
  private static final long MAX_EXTRA_FRAMES = 3L * Runs.YEAR;

  @Getter(AccessLevel.PACKAGE)
  private final City city;

  private final MoveRecorder recorder;

  @Getter(AccessLevel.PACKAGE)
  private final PlayerHand hand;

  PlayedCity(City city, MoveRecorder recorder) {
    this.city = city;
    this.recorder = recorder;
    hand = new PlayerHand(city, recorder);
  }

  /**
   * The city opened again from the bytes of its file, which goes on with the moves of the run. The
   * reopening gives chance the seed from now on, as the game does.
   */
  PlayedCity reopened(long seed) throws IOException {
    byte[] file = city.getStorage().toBytes();
    City opened = new City(new Random(0));
    opened.getStorage().open(new ByteArrayInputStream(file));
    MoveRecorder again = new MoveRecorder();
    Foundings.watch(opened, again);
    again.resume(record(), ReplayForm.reopening(file, seed));
    return new PlayedCity(opened, again);
  }

  /** Lets the city run for the given number of frames, as the simulation of the game does. */
  void run(long frames) {
    for (long frame = 0; frame < frames; frame++) {
      city.getSimulation().step().animate();
    }
  }

  /**
   * Runs frame by frame until the run has closed the given number of years. A year closes some
   * frames after the frames of the years before, so ten years are not always ten times a year.
   */
  void runUntilYears(int years) {
    for (long extra = 0; extra < MAX_EXTRA_FRAMES; extra++) {
      if (closedYears() >= years) {
        return;
      }
      run(1);
    }
    throw new IllegalStateException("The run closed no " + years + " years");
  }

  /** The budget as the budget window changes it, which notes every change. */
  BudgetControl budget() {
    return recorder.noting(city.getBudget());
  }

  /** The moves of the run as the recorder holds them now. */
  RunRecord record() {
    return recorder.getRecord().orElseThrow();
  }

  /** The record as the game asks for it, empty if the log is closed. */
  Optional<RunRecord> recordIfKept() {
    return recorder.getRecord();
  }

  private int closedYears() {
    return city.getRun().getState().orElseThrow().years().size();
  }
}
