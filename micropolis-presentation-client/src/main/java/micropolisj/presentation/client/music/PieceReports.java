package micropolisj.presentation.client.music;

import micropolisj.foundation.audio.MusicListener;

/** Passes on what one piece reports. */
record PieceReports(Runnable onEndingSoon, Runnable onEnded) implements MusicListener {
  @Override
  public void endingSoon() {
    onEndingSoon.run();
  }

  @Override
  public void ended() {
    onEnded.run();
  }
}
