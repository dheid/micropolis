package micropolisj.presentation.client.music;

import java.lang.ref.WeakReference;
import java.net.URL;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MusicStyle;
import org.jspecify.annotations.Nullable;

/**
 * The music of the disasters in the modern mode. A disaster takes the place of the piece that
 * plays, and when the danger is over the program goes on. It has a timer only during a disaster,
 * and none while the simulation is halted, because no danger ends then.
 */
final class DisasterMusic {
  /** The piece before fades out and that of the disaster fades in, both over this time. */
  static final Duration BEGIN_FADE = Duration.ofSeconds(4);

  /** How long a piece plays at least, however soon the danger is over. */
  static final Duration SHORTEST = Duration.ofSeconds(45);

  static final Duration END_FADE = Duration.ofSeconds(8);

  /** The time after a piece in which no other one begins: many small fires are no alarm. */
  static final Duration RESPITE = Duration.ofMinutes(5);

  /** How often the city is asked whether the danger is over, once it may be. */
  private static final Duration LOOK_INTERVAL = Duration.ofSeconds(1);

  /** An airplane crash and other accidents are over in a moment and have no music. */
  private static final Map<MicropolisMessage, Disaster> REPORTS =
      Map.of(
          MicropolisMessage.FIRE_REPORT, Disaster.FIRE,
          MicropolisMessage.MELTDOWN_REPORT, Disaster.MELTDOWN,
          MicropolisMessage.FLOOD_REPORT, Disaster.FLOOD,
          MicropolisMessage.TORNADO_REPORT, Disaster.TORNADO,
          MicropolisMessage.EARTHQUAKE_REPORT, Disaster.EARTHQUAKE,
          MicropolisMessage.MONSTER_REPORT, Disaster.MONSTER);

  private final MusicOutput output;
  private final MusicRepertoire repertoire;
  private final MusicDirector director;
  private final Scheduler scheduler;
  private final Clock clock;
  private final Supplier<MusicScene> scenes;
  private final RunningTime time;

  // those that struck since the music began, empty while no disaster has the music
  private final Set<Disaster> raging = EnumSet.noneOf(Disaster.class);
  private WeakReference<@Nullable Object> city = new WeakReference<>(null);
  private GameOptions options = GameOptions.defaults().withMusic(false);
  private boolean sounding;
  private Instant quietUntil = Instant.EPOCH;
  private @Nullable ScheduledTask nextLook;

  DisasterMusic(
      MusicOutput output,
      MusicRepertoire repertoire,
      MusicDirector director,
      Scheduler scheduler,
      Clock clock,
      Supplier<MusicScene> scenes) {
    this.output = output;
    this.repertoire = repertoire;
    this.director = director;
    this.scheduler = scheduler;
    this.clock = clock;
    this.scenes = scenes;
    time = new RunningTime(clock);
  }

  /** Takes over a change of the settings or another city, which end the music of a disaster. */
  void apply(GameOptions chosen) {
    options = chosen;
    if (raging.isEmpty()) {
      return;
    }
    MusicScene scene = scenes.get();
    if (!city.refersTo(scene.city()) || !isWantedIn(scene)) {
      giveUp();
    }
  }

  /** Begins the music of a disaster, unless another one has it or had it a short while ago. */
  void received(MicropolisMessage message) {
    Disaster disaster = REPORTS.get(message);
    if (disaster == null) {
      return;
    }
    if (!raging.isEmpty()) {
      raging.add(disaster);
      return;
    }
    Optional<URL> file = repertoire.disasterFile(disaster);
    MusicScene scene = scenes.get();
    if (file.isPresent() && isWantedIn(scene) && !clock.instant().isBefore(quietUntil)) {
      raging.add(disaster);
      city = new WeakReference<>(scene.city());
      begin(file.orElseThrow());
    }
  }

  private boolean isWantedIn(MusicScene scene) {
    return options.music()
        && scene.mode() == GameMode.MODERN
        && options.musicStyle() == MusicStyle.MODERN;
  }

  private void begin(URL file) {
    output.fadeOut(BEGIN_FADE);
    director.halt(MusicState.GIVING_WAY);
    sounding = true;
    output.play(
        List.of(file), BEGIN_FADE, new PieceReports(() -> {}, () -> fallSilent(Duration.ZERO)));
    time.restart();
    schedule();
  }

  /** Follows whether the simulation is halted, by a pause or because nobody watches. */
  void hold(boolean halted) {
    if (halted != time.isHeld()) {
      time.hold(halted);
      schedule();
    }
  }

  /** Ends the music of a disaster at once; the program may begin anew. */
  void giveUp() {
    if (sounding) {
      output.fadeOut(MusicOutput.SWITCH_OFF);
      fallSilent(MusicOutput.SWITCH_OFF);
    }
    raging.clear();
    schedule();
    director.halt(MusicState.IDLE);
  }

  private void schedule() {
    if (nextLook != null) {
      nextLook.cancel();
      nextLook = null;
    }
    if (raging.isEmpty() || time.isHeld()) {
      return;
    }
    Duration missing = SHORTEST.minus(time.elapsed());
    Duration wait = missing.compareTo(LOOK_INTERVAL) > 0 ? missing : LOOK_INTERVAL;
    nextLook = scheduler.repeat((int) wait.toMillis(), this::look);
  }

  private void look() {
    Danger danger = scenes.get().danger();
    if (time.elapsed().compareTo(SHORTEST) >= 0 && raging.stream().noneMatch(danger::lasts)) {
      end();
    } else {
      schedule();
    }
  }

  private void end() {
    Duration silence = MusicSelection.PAUSE;
    if (sounding) {
      output.fadeOut(END_FADE);
      fallSilent(END_FADE);
      silence = silence.plus(END_FADE);
    }
    raging.clear();
    schedule();
    director.goOn(silence);
  }

  private void fallSilent(Duration fromNow) {
    sounding = false;
    quietUntil = clock.instant().plus(fromNow).plus(RESPITE);
  }
}
