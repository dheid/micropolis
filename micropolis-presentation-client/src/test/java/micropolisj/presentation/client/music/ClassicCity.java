package micropolisj.presentation.client.music;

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

  /** Plays until that many pieces have begun. */
  static void hear(MusicStage city, int pieces) {
    city.play();
    for (int ended = 1; ended < pieces; ended++) {
      city.finishPiece();
      city.wake();
    }
  }
}
