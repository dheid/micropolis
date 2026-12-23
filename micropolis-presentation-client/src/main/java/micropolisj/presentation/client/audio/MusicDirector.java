package micropolisj.presentation.client.audio;

import java.lang.ref.WeakReference;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.gameplay.setting.GameMode;
import org.jspecify.annotations.Nullable;

/**
 * Plays one piece after the other. It looks at the city only when the next piece is chosen: when
 * the output reports the coming end of a piece, when a silence is over or when the music starts. A
 * piece that plays is left alone, except when the player leaves the modern mode.
 */
final class MusicDirector {
  /** The first piece after the start of the game comes slowly, so that nobody is startled. */
  static final Duration FIRST_FADE_IN = Duration.ofSeconds(20);

  /** How long a silence lasts after which there may be a piece where there was none. */
  static final Duration EMPTY_PROGRAM_SILENCE = Duration.ofMinutes(3);

  private static final int FEWEST_UNBROKEN = 2;
  private static final int UNBROKEN_CHOICES = 2;

  private final MusicOutput output;
  private final MusicRepertoire repertoire;
  private final MusicSelection selection;
  private final MusicMemory memory = new MusicMemory();
  private final MusicSilence silence;
  private final Clock clock;
  private final RandomGenerator random;
  private final Supplier<MusicScene> scenes;

  private MusicState state = MusicState.IDLE;
  // the piece that plays, or the one that follows the silence
  private String piece = "";
  private Optional<NextPiece> planned = Optional.empty();
  private @Nullable MusicSituation plannedFor;
  private int generation;
  private boolean wanted;
  private boolean away;
  private boolean heard;
  private WeakReference<@Nullable Object> lastCity = new WeakReference<>(null);
  private GameMode lastMode = GameMode.CLASSIC;

  MusicDirector(
      MusicOutput output,
      MusicRepertoire repertoire,
      Scheduler scheduler,
      Clock clock,
      RandomGenerator random,
      Supplier<MusicScene> scenes) {
    this.output = output;
    this.repertoire = repertoire;
    this.selection = new MusicSelection(repertoire);
    this.silence = new MusicSilence(clock, scheduler);
    this.clock = clock;
    this.random = random;
    this.scenes = scenes;
  }

  /** Takes over a change of the settings or another city. */
  void apply(boolean musicWanted) {
    wanted = musicWanted;
    MusicScene scene = scenes.get();
    boolean left =
        lastCity.refersTo(scene.city())
            && lastMode == GameMode.MODERN
            && scene.mode() == GameMode.CLASSIC;
    lastCity = new WeakReference<>(scene.city());
    lastMode = scene.mode();
    if (wanted) {
      follow(scene, left);
    } else {
      halt();
    }
  }

  private void follow(MusicScene scene, boolean leftModern) {
    if (leftModern) {
      if (state == MusicState.PLAYING || state == MusicState.ENDING) {
        output.fadeOut(MusicOutput.SWITCH_OFF);
      }
      halt();
    } else if (scene.mode() == GameMode.CLASSIC) {
      // a piece of the city before plays to its end, but no timer runs for another one
      if (state == MusicState.ENDING || state == MusicState.RESTING) {
        halt();
      }
    } else if (state == MusicState.IDLE && !away) {
      choose(scene)
          .ifPresentOrElse(
              next -> play(next.name()), () -> rest(EMPTY_PROGRAM_SILENCE, Optional.empty()));
    }
  }

  /** Whether the game is paused because nobody sees it: then no piece starts and no timer runs. */
  void setAway(boolean nobodyListens) {
    away = nobodyListens;
    silence.hold(away);
    if (!away) {
      apply(wanted);
    }
  }

  /** Forgets what was waited for; late reports of a piece are ignored. */
  void halt() {
    generation++;
    silence.cancel();
    if (state == MusicState.PLAYING) {
      memory.ended(piece, clock.instant());
    }
    state = MusicState.IDLE;
  }

  private void play(String next) {
    piece = next;
    state = MusicState.PLAYING;
    generation++;
    int started = generation;
    Duration fadeIn = heard ? MusicOutput.CROSSFADE : FIRST_FADE_IN;
    heard = true;
    output.play(
        List.of(repertoire.fileOf(next)),
        fadeIn,
        new PieceReports(
            () -> {
              if (started == generation) {
                endingSoon();
              }
            },
            () -> {
              if (started == generation && state == MusicState.ENDING) {
                rest(planned.map(NextPiece::silence).orElse(EMPTY_PROGRAM_SILENCE), planned);
              }
            }));
  }

  private void endingSoon() {
    memory.ended(piece, clock.instant().plus(MusicOutput.CROSSFADE));
    MusicScene scene = scenes.get();
    if (scene.mode() == GameMode.CLASSIC) {
      state = MusicState.IDLE;
      return;
    }
    planned = choose(scene);
    if (planned.map(next -> next.silence().isZero()).orElse(false)) {
      play(planned.orElseThrow().name());
    } else {
      state = MusicState.ENDING;
    }
  }

  private void rest(Duration length, Optional<NextPiece> next) {
    planned = next;
    state = MusicState.RESTING;
    silence.begin(length, this::wake);
  }

  private void wake() {
    MusicScene scene = scenes.get();
    memory.rested(FEWEST_UNBROKEN + random.nextInt(UNBROKEN_CHOICES));
    if (planned.isPresent() && scene.situationAt(clock).equals(plannedFor)) {
      play(planned.orElseThrow().name());
      return;
    }
    // no piece was planned, or the city or the time of day changed during the silence
    planned = choose(scene);
    if (planned.isEmpty()) {
      rest(EMPTY_PROGRAM_SILENCE, planned);
    } else if (planned.orElseThrow().silence().compareTo(silence.elapsed()) > 0) {
      silence.lengthen(planned.orElseThrow().silence(), this::wake);
    } else {
      play(planned.orElseThrow().name());
    }
  }

  private Optional<NextPiece> choose(MusicScene scene) {
    plannedFor = scene.situationAt(clock);
    return selection.next(
        plannedFor,
        memory.history(),
        clock.instant(),
        new MusicDraw(random.nextDouble(), random.nextDouble()));
  }
}
