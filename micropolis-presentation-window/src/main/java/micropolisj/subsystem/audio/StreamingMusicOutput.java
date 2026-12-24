package micropolisj.subsystem.audio;

import static com.google.common.base.Preconditions.checkArgument;
import static micropolisj.subsystem.audio.MusicLevels.checkLevel;

import java.net.URL;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.foundation.audio.MusicOutput;

/**
 * Plays MP3 files of 48 kHz on the audio device of the computer, streamed and mixed on a thread of
 * its own.
 */
public final class StreamingMusicOutput implements MusicOutput {
  private final Executor listenerThread;
  private final MusicThread music;

  /** Counts the pieces that the caller started or discarded; a call of an older one is dropped. */
  private final AtomicInteger current = new AtomicInteger();

  /**
   * @param listenerThread runs the calls of the listeners; it must be the thread that calls this
   *     object, on the desktop the event thread
   */
  public StreamingMusicOutput(Executor listenerThread) {
    this(listenerThread, JavaSoundMusicDevice.forMusic());
  }

  StreamingMusicOutput(Executor listenerThread, MusicDevice device) {
    this.listenerThread = listenerThread;
    this.music = new MusicThread(device);
  }

  @Override
  public void play(List<URL> layers, Duration fadeIn, MusicListener listener) {
    checkArgument(!layers.isEmpty(), "a piece needs a file");
    List<URL> files = List.copyOf(layers);
    int piece = current.incrementAndGet();
    MusicListener relay =
        new CurrentPieceListener(listener, listenerThread, () -> current.get() == piece);
    music.run(new NewPiece(files, fadeIn, relay));
  }

  @Override
  public void fadeOut(Duration length) {
    current.incrementAndGet();
    music.apply(mixer -> mixer.fadeOut(length));
  }

  @Override
  public void stop() {
    current.incrementAndGet();
    music.apply(mixer -> mixer.fadeOut(Duration.ZERO));
  }

  @Override
  public void pause(Duration fade) {
    music.apply(mixer -> mixer.pause(fade));
  }

  @Override
  public void resume(Duration fade) {
    music.apply(mixer -> mixer.resume(fade));
  }

  @Override
  public void setVolume(double volume) {
    checkLevel(volume);
    music.apply(mixer -> mixer.getLevels().setVolume(volume));
  }

  @Override
  public void soften(double level, Duration fade) {
    checkLevel(level);
    music.apply(mixer -> mixer.getLevels().soften(level, fade));
  }

  @Override
  public void dip(double level, Duration fade, Duration hold) {
    checkLevel(level);
    music.apply(mixer -> mixer.getLevels().dip(level, fade, hold));
  }

  @Override
  public void setLayerLevels(List<Double> levels, Duration fade) {
    levels.forEach(MusicLevels::checkLevel);
    List<Double> copy = List.copyOf(levels);
    music.apply(mixer -> mixer.setLayerLevels(copy, fade));
  }

  @Override
  public void close() {
    current.incrementAndGet();
    music.close();
  }
}
