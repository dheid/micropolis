package micropolisj.presentation.client.audio;

import java.lang.ref.WeakReference;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameMode;
import org.jspecify.annotations.Nullable;

/** What the music knows of the game: whether one runs yet, and how the city changed. */
@RequiredArgsConstructor
final class MusicalGame {
  private final Clock clock;

  private GamePhase phase = GamePhase.OPENING;
  private WeakReference<@Nullable Object> lastCity = new WeakReference<>(null);
  private GameMode lastMode = GameMode.CLASSIC;

  /** The window shows, with a city that is continued or with the start dialog. */
  void begin(boolean cityContinued, MusicScene scene) {
    phase = cityContinued ? GamePhase.GAME : GamePhase.START_DIALOG;
    remember(scene);
  }

  boolean isOpening() {
    return phase == GamePhase.OPENING;
  }

  boolean isStartDialogOpen() {
    return phase == GamePhase.START_DIALOG;
  }

  /** Whether the city that is played has no music, because it is in the classic mode. */
  boolean isSilent(MusicScene scene) {
    return phase == GamePhase.GAME && scene.mode() == GameMode.CLASSIC;
  }

  /** Looks at the city again and tells what changed. */
  GameChange follow(MusicScene scene) {
    boolean sameCity = lastCity.refersTo(scene.city());
    boolean leftModern = lastMode == GameMode.MODERN && scene.mode() == GameMode.CLASSIC;
    remember(scene);
    if (phase == GamePhase.START_DIALOG && !sameCity) {
      phase = GamePhase.GAME;
      return GameChange.BEGAN;
    }
    return phase == GamePhase.GAME && sameCity && leftModern
        ? GameChange.LEFT_MODERN
        : GameChange.NOTHING;
  }

  MusicSituation situationIn(MusicScene scene) {
    return isStartDialogOpen() ? MusicSituation.START : scene.situationAt(clock);
  }

  private void remember(MusicScene scene) {
    lastCity = new WeakReference<>(scene.city());
    lastMode = scene.mode();
  }
}
