package micropolisj.presentation.client.music;

import java.lang.ref.WeakReference;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MusicStyle;
import org.jspecify.annotations.Nullable;

/** What the music knows of the game: whether one runs yet, and which music belongs to it. */
@RequiredArgsConstructor
final class MusicalGame {
  private final Clock clock;

  private GamePhase phase = GamePhase.OPENING;
  private WeakReference<@Nullable Object> lastCity = new WeakReference<>(null);
  private Soundtrack lastSoundtrack = Soundtrack.SILENCE;
  private GameOptions options = GameOptions.defaults();

  /** The window shows, with a city that is continued or with the start dialog. */
  void begin(boolean cityContinued, Object city) {
    phase = cityContinued ? GamePhase.GAME : GamePhase.START_DIALOG;
    lastCity = new WeakReference<>(city);
  }

  boolean isOpening() {
    return phase == GamePhase.OPENING;
  }

  /** Looks at the city and the choices of the player again and tells what changed. */
  GameChange follow(MusicScene scene, GameOptions chosen) {
    boolean sameCity = lastCity.refersTo(scene.city());
    boolean began = phase == GamePhase.START_DIALOG && !sameCity;
    if (began) {
      phase = GamePhase.GAME;
    }
    options = chosen;
    lastCity = new WeakReference<>(scene.city());
    Soundtrack before = lastSoundtrack;
    lastSoundtrack = soundtrackOf(scene);
    if (began) {
      return GameChange.BEGAN;
    }
    return sameCity && lastSoundtrack != before ? GameChange.OTHER_MUSIC : GameChange.NOTHING;
  }

  /** Which music belongs to what is shown now. */
  Soundtrack soundtrackOf(MusicScene scene) {
    if (phase == GamePhase.START_DIALOG) {
      return Soundtrack.START;
    }
    if (scene.mode() == GameMode.CLASSIC) {
      return options.classicModeMusic() ? Soundtrack.CLASSIC : Soundtrack.SILENCE;
    }
    return options.musicStyle() == MusicStyle.CLASSIC ? Soundtrack.CLASSIC : Soundtrack.MODERN;
  }

  MusicSituation situationIn(MusicScene scene) {
    Soundtrack soundtrack = soundtrackOf(scene);
    return soundtrack == Soundtrack.MODERN
        ? scene.situationAt(clock)
        : MusicSituation.whereverIs(soundtrack);
  }
}
