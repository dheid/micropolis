package micropolisj.presentation.client.audio;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.presentation.client.setting.GameOptions;

/**
 * Plays one piece after the other. It looks at the city only when the next piece is chosen: when
 * the output reports the coming end of a piece, when a silence is over or when the music starts. A
 * piece that plays is left alone, except when the player gives the running city other music, by its
 * mode or by the settings, and even then the start music plays to its end.
 */
final class MusicDirector {
  /** A first piece of the city comes slowly, so that nobody is startled. */
  static final Duration FIRST_FADE_IN = Duration.ofSeconds(20);

  /** The start music opens lively, so its first seconds must be heard, but without a fright. */
  static final Duration START_FADE_IN = Duration.ofSeconds(3);

  /** How long a silence lasts after which there may be a piece where there was none. */
  static final Duration EMPTY_PROGRAM_SILENCE = Duration.ofMinutes(3);

  private final MusicOutput output;
  private final MusicProgram program;
  private final MusicSilence silence;
  private final MusicalGame game;
  private final Supplier<MusicScene> scenes;

  private MusicState state = MusicState.IDLE;
  // the piece that plays, or the last one that did
  private String piece = "";
  private int generation;
  private GameOptions options = GameOptions.defaults().withMusic(false);
  private boolean away;
  private boolean heard;

  MusicDirector(
      MusicOutput output,
      MusicRepertoire repertoire,
      Scheduler scheduler,
      Clock clock,
      RandomGenerator random,
      Supplier<MusicScene> scenes) {
    this.output = output;
    this.program = new MusicProgram(repertoire, clock, random);
    this.silence = new MusicSilence(clock, scheduler);
    this.game = new MusicalGame(clock);
    this.scenes = scenes;
  }

  /** The window shows; before that, nothing plays. */
  void begin(boolean cityContinued) {
    game.begin(cityContinued, scenes.get().city());
    apply(options);
  }

  /** Takes over a change of the settings or another city. */
  void apply(GameOptions chosen) {
    options = chosen;
    if (game.isOpening()) {
      return;
    }
    MusicScene scene = scenes.get();
    GameChange change = game.follow(scene, options);
    if (change == GameChange.OTHER_MUSIC && isUnfitting(game.soundtrackOf(scene))) {
      output.fadeOut(MusicOutput.SWITCH_OFF);
      halt();
    } else if (change != GameChange.NOTHING && state != MusicState.PLAYING) {
      // the new music does not wait for a silence of the one before
      halt();
    }
    if (options.music()) {
      follow(scene);
    } else {
      halt();
    }
  }

  /** Whether a piece plays that belongs neither to the music wanted now nor to the start dialog. */
  private boolean isUnfitting(Soundtrack now) {
    Soundtrack playing = MusicRepertoire.soundtrackOf(piece);
    return (state == MusicState.PLAYING || state == MusicState.ENDING)
        && playing != now
        && playing != Soundtrack.START;
  }

  private void follow(MusicScene scene) {
    if (program.hasNothingFor(game.soundtrackOf(scene))) {
      // the start music or a piece of the city before plays to its end, but no timer runs for
      // another one
      if (state == MusicState.ENDING || state == MusicState.RESTING) {
        halt();
      }
    } else if (state == MusicState.IDLE && !away) {
      Optional<NextPiece> next = program.plan(game.situationIn(scene));
      if (next.isPresent()) {
        play(next.orElseThrow().name());
      } else {
        rest(EMPTY_PROGRAM_SILENCE);
      }
    }
  }

  /** Whether the game is paused because nobody sees it: then no piece starts and no timer runs. */
  void setAway(boolean nobodyListens) {
    away = nobodyListens;
    silence.hold(away);
    if (!away) {
      apply(options);
    }
  }

  /** Forgets what was waited for; late reports of a piece are ignored. */
  void halt() {
    generation++;
    silence.cancel();
    if (state == MusicState.PLAYING) {
      program.ended(piece, Duration.ZERO);
    }
    state = MusicState.IDLE;
  }

  private void play(String next) {
    piece = next;
    state = MusicState.PLAYING;
    generation++;
    int started = generation;
    Duration fadeIn = heard ? MusicOutput.CROSSFADE : FIRST_FADE_IN;
    if (MusicRepertoire.START.equals(next)) {
      fadeIn = START_FADE_IN;
    }
    heard = true;
    output.play(
        List.of(program.fileOf(next)),
        fadeIn,
        new PieceReports(
            () -> {
              if (started == generation) {
                endingSoon();
              }
            },
            () -> {
              if (started == generation && state == MusicState.ENDING) {
                rest(program.getPlanned().map(NextPiece::silence).orElse(EMPTY_PROGRAM_SILENCE));
              }
            }));
  }

  private void endingSoon() {
    program.ended(piece, MusicOutput.CROSSFADE);
    MusicScene scene = scenes.get();
    if (program.hasNothingFor(game.soundtrackOf(scene))) {
      state = MusicState.IDLE;
      return;
    }
    Optional<NextPiece> next = program.plan(game.situationIn(scene));
    if (next.map(each -> each.silence().isZero()).orElse(false)) {
      play(next.orElseThrow().name());
    } else {
      state = MusicState.ENDING;
    }
  }

  private void rest(Duration length) {
    state = MusicState.RESTING;
    silence.begin(length, this::wake);
  }

  private void wake() {
    program.rested();
    MusicSituation situation = game.situationIn(scenes.get());
    Optional<NextPiece> planned = program.stillFitting(situation);
    if (planned.isPresent()) {
      play(planned.orElseThrow().name());
      return;
    }
    // no piece was planned, or the city or the time of day changed during the silence
    Optional<NextPiece> next = program.plan(situation);
    if (next.isEmpty()) {
      rest(EMPTY_PROGRAM_SILENCE);
    } else if (next.orElseThrow().silence().compareTo(silence.elapsed()) > 0) {
      silence.lengthen(next.orElseThrow().silence(), this::wake);
    } else {
      play(next.orElseThrow().name());
    }
  }
}
