package micropolisj.presentation.client.music;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.util.Random;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.loop.IdlePause;
import micropolisj.presentation.client.setting.GameOptions;

/**
 * The music behind the game, at the volume the player chose: the start music in the start dialog,
 * then one piece after the other. In the modern mode they fit the city and the light on the map or
 * have the style of the classic mode; the classic mode is silent until the player wants music
 * there.
 */
public final class BackgroundMusic implements AutoCloseable {
  /** The share of its level at which the music plays while the player has paused the game. */
  private static final double PAUSED_LEVEL = 0.5;

  private static final Duration SOFTEN_FADE = Duration.ofSeconds(1);

  private static final double DECIBELS_BELOW_SIGNAL = -8;

  /** The share of its level at which the music plays below a musical signal. */
  private static final double BELOW_SIGNAL = Math.pow(10, DECIBELS_BELOW_SIGNAL / 20);

  private static final Duration SIGNAL_FADE = Duration.ofMillis(500);

  private final MusicOutput output;
  private final MusicDirector director;
  private final DisasterMusic disasters;
  private final Supplier<MusicScene> scenes;
  private final PlayerPause pause = new PlayerPause();

  private boolean playing;
  private boolean softened;
  private boolean away;

  BackgroundMusic(
      MusicOutput output,
      MusicRepertoire repertoire,
      Scheduler scheduler,
      Clock clock,
      RandomGenerator random,
      Supplier<MusicScene> scenes) {
    this.output = output;
    this.scenes = scenes;
    director = new MusicDirector(output, repertoire, scheduler, clock, random, scenes);
    disasters = new DisasterMusic(output, repertoire, director, scheduler, clock, scenes);
  }

  /**
   * The music of the game. Its random numbers are its own, so that it does not touch those of the
   * simulation.
   *
   * @param scheduler wakes the music after a silence, also while the simulation is halted
   * @param pauses tells the music when the game is paused
   * @param scenes what is shown when the next piece is chosen
   */
  public static BackgroundMusic forGame(
      MusicOutput output, Scheduler scheduler, IdlePause pauses, Supplier<MusicScene> scenes) {
    BackgroundMusic music =
        new BackgroundMusic(
            output,
            MusicRepertoire.ofGame(),
            scheduler,
            Clock.system(ZoneId.systemDefault()),
            new Random(),
            scenes);
    pauses.setPauseListener(music::follow);
    pauses.setHaltListener(music::hold);
    return music;
  }

  /**
   * The window shows. Until then nothing plays, because the city behind it is only a placeholder.
   *
   * @param cityContinued whether the last city goes on; otherwise the start dialog is open
   */
  public void begin(boolean cityContinued) {
    director.begin(cityContinued);
  }

  /** Takes over the choices of the player and the city that is shown; heard at once. */
  public void apply(GameOptions options) {
    output.setVolume(amplitudeOf(options.musicVolume()));
    if (playing && !options.music()) {
      output.fadeOut(MusicOutput.SWITCH_OFF);
    }
    playing = options.music();
    // first, so that the program finds its place free when the music of a disaster ends
    disasters.apply(options);
    director.apply(options);
  }

  /**
   * Follows the pauses of the game: the music is softer while the player has paused, and waits
   * while the game waits out of sight. A city that is paused from the start does not count until it
   * has run, so that the music is heard in full when a game begins.
   *
   * @param paused whether the speed of the city that is shown is the pause
   */
  public void follow(boolean paused, boolean waitingOutOfSight) {
    boolean pausedByPlayer = pause.follow(scenes.get().city(), paused);
    if (pausedByPlayer != softened) {
      softened = pausedByPlayer;
      output.soften(softened ? PAUSED_LEVEL : 1, SOFTEN_FADE);
    }
    if (waitingOutOfSight != away) {
      away = waitingOutOfSight;
      if (away) {
        output.pause(MusicOutput.SWITCH_OFF);
      } else {
        output.resume(MusicOutput.SWITCH_OFF);
      }
      director.setAway(away);
    }
  }

  /** Hears what happens in the city, because a disaster has music of its own. */
  public void received(MicropolisMessage message) {
    disasters.received(message);
  }

  /**
   * Goes down for a musical signal that is heard above the music, and comes back by itself.
   *
   * @param signal how long the music stays low, between going down and coming back
   */
  public void makeRoomFor(Duration signal) {
    output.dip(BELOW_SIGNAL, SIGNAL_FADE, signal);
  }

  /** Follows whether the simulation is halted: then no disaster comes to its end. */
  void hold(boolean halted) {
    disasters.hold(halted);
  }

  @Override
  public void close() {
    disasters.giveUp();
    output.close();
  }

  // the ear hears amplitude roughly logarithmically: with the square of the setting, 60 is about
  // 9 dB below the loudest and sounds a bit more than half as loud (10 dB less sound half as loud),
  // where the setting itself would leave the upper half of the slider with little to hear
  private static double amplitudeOf(int volume) {
    double share = (double) volume / GameOptions.MAX_MUSIC_VOLUME;
    return share * share;
  }
}
