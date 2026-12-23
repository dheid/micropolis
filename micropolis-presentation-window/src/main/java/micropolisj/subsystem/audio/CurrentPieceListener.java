package micropolisj.subsystem.audio;

import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import micropolisj.foundation.audio.MusicListener;

/**
 * Passes the calls of a piece on to the thread of the caller, unless the caller has replaced or
 * discarded the piece by then.
 */
record CurrentPieceListener(MusicListener listener, Executor thread, BooleanSupplier isCurrent)
    implements MusicListener {

  @Override
  public void endingSoon() {
    pass(listener::endingSoon);
  }

  @Override
  public void ended() {
    pass(listener::ended);
  }

  private void pass(Runnable call) {
    thread.execute(() -> {
      if (isCurrent.getAsBoolean()) {
        call.run();
      }
    });
  }
}
