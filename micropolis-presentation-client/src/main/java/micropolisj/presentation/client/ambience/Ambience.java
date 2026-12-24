package micropolisj.presentation.client.ambience;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import micropolisj.foundation.audio.AmbienceOutput;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.presentation.client.audio.SoundSet;
import micropolisj.presentation.client.audio.SoundStage;
import micropolisj.presentation.client.audio.SoundVariants;
import micropolisj.presentation.client.loop.IdlePause;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.setting.GameOptions;
import org.jspecify.annotations.Nullable;

/**
 * The living city behind the game: quiet sounds of what the map shows, in the modern mode only. It
 * looks at the view twice a second, but only while it is heard: it is silent and has no timer while
 * the player switched it off or down to 0, the game is paused, out of sight or saves battery. While
 * a dialog is open the last mix goes on more softly, because the view does not move then.
 */
public final class Ambience {
  /** How often the view is looked at, often enough that a new place is heard within a second. */
  static final int LOOK_MILLIS = 500;

  /** The level while a dialog is open, 4 dB down (sound direction, "Priority and room"). */
  static final double UNDER_A_DIALOG = 0.63;

  private static final Duration SWITCH_OFF = Duration.ofSeconds(1);

  private final AmbienceOutput output;
  private final AmbienceProgram program;
  private final Scheduler scheduler;
  private final Clock clock;
  private final MapView view;
  private final Supplier<AmbienceScene> scenes;

  private GameOptions options = GameOptions.defaults();
  private boolean watched;
  private boolean dialogOpen;
  private boolean heard;
  private @Nullable ScheduledTask looking;

  Ambience(
      AmbienceOutput output,
      SoundVariants variants,
      Scheduler scheduler,
      Clock clock,
      RandomGenerator random,
      MapView view,
      Supplier<AmbienceScene> scenes) {
    this.output = output;
    this.scheduler = scheduler;
    this.clock = clock;
    this.view = view;
    this.scenes = scenes;
    AmbienceFiles files = new AmbienceFiles(variants);
    SoundStage stage = new SoundStage(view::getVisibleTiles);
    program =
        new AmbienceProgram(
            output,
            files,
            new SingleSounds(output, files, stage, random),
            new CarPasses(output, files, stage, random),
            List.of(
                new WholeCity(),
                new Districts(random),
                new Traffic(random),
                new Nature(random),
                new Vehicles(random),
                new Construction()));
  }

  /**
   * The ambience of the game. Its random numbers are its own, so that it does not touch those of
   * the simulation.
   *
   * @param scheduler repeats the look at the view while the ambience is heard
   * @param pauses tells whether the game runs and is in sight
   * @param simulation tells whether a dialog is open
   * @param scenes what is shown when the ambience looks
   */
  public static Ambience forGame(
      AmbienceOutput output,
      Scheduler scheduler,
      MapView view,
      IdlePause pauses,
      SimulationLoop simulation,
      Supplier<AmbienceScene> scenes) {
    Random random = new Random();
    Ambience ambience =
        new Ambience(
            output,
            new SoundVariants(SoundSet::files, random),
            scheduler,
            Clock.system(ZoneId.systemDefault()),
            random,
            view,
            scenes);
    pauses.setWatchListener(ambience::follow);
    simulation.getQuestions().setListener(ambience::setDialogOpen);
    return ambience;
  }

  /** Takes over the choices of the player and the city that is shown; heard at once. */
  public void apply(GameOptions chosen) {
    options = chosen;
    update();
  }

  /** Follows whether the game runs and whether its window is in sight. */
  void follow(boolean gameRunning, boolean windowVisible) {
    watched = gameRunning && windowVisible;
    update();
  }

  /** Follows whether a dialog is open, under which the ambience goes on more softly. */
  void setDialogOpen(boolean open) {
    dialogOpen = open;
    output.soften(open ? UNDER_A_DIALOG : 1);
    update();
  }

  private void update() {
    if (!isWanted()) {
      silence();
      return;
    }
    output.setVolume((double) options.ambienceVolume() / GameOptions.MAX_AMBIENCE_VOLUME);
    if (dialogOpen) {
      stopLooking();
    } else if (looking == null) {
      looking = scheduler.repeat(LOOK_MILLIS, this::lookAgain);
    }
    if (!heard) {
      heard = true;
      look(0);
    }
  }

  private boolean isWanted() {
    return watched
        && options.ambience()
        && options.ambienceVolume() > 0
        && scenes.get().hasAmbience();
  }

  private void lookAgain() {
    if (isWanted()) {
      look(LOOK_MILLIS);
    } else {
      silence();
    }
  }

  private void look(int millis) {
    AmbienceScene scene = scenes.get();
    program.look(
        scene.map(),
        view.getVisibleTiles(),
        ZoomRange.fromTileSize(view.getTileSize()),
        scene.isDark(clock),
        millis);
  }

  private void silence() {
    stopLooking();
    if (heard) {
      heard = false;
      output.fadeOut(SWITCH_OFF);
    }
  }

  private void stopLooking() {
    if (looking != null) {
      looking.cancel();
      looking = null;
    }
  }
}
