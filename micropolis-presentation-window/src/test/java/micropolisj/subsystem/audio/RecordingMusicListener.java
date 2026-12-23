package micropolisj.subsystem.audio;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import lombok.Getter;
import micropolisj.foundation.audio.MusicListener;

/** Notes what a piece reports, on whatever thread it reports it. */
final class RecordingMusicListener implements MusicListener {

  static final String ENDING_SOON_CALL = "endingSoon";
  static final String END_CALL = "ended";

  @Getter private final BlockingQueue<String> calls = new LinkedBlockingQueue<>();

  @Override
  public void endingSoon() {
    calls.add(ENDING_SOON_CALL);
  }

  @Override
  public void ended() {
    calls.add(END_CALL);
  }

  /** Waits for the next call, or gives up with an empty text. */
  String awaitCall() throws InterruptedException {
    String call = calls.poll(5, TimeUnit.SECONDS);
    return call == null ? "" : call;
  }
}
