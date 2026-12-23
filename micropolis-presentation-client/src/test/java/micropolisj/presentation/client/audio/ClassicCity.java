package micropolisj.presentation.client.audio;

import micropolisj.gameplay.setting.GameMode;

/** A city in the classic mode whose music the player switched on. */
final class ClassicCity {
  private ClassicCity() {}

  static MusicStage withPieces(String... pieces) {
    MusicStage city = new MusicStage(pieces);
    city.setMode(GameMode.CLASSIC);
    city.setClassicModeMusic(true);
    return city;
  }

  /** Plays until that many pieces have begun; between two of them, there may be a silence. */
  static void hear(MusicStage city, int pieces) {
    city.play();
    int longest = 2 * pieces;
    for (int step = 0; step < longest && city.played().size() < pieces; step++) {
      if (city.getScheduler().activeTasks() == 0) {
        city.finishPiece();
      } else {
        city.wake();
      }
    }
  }
}
