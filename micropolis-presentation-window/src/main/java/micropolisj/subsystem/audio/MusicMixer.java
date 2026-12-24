package micropolisj.subsystem.audio;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import lombok.Getter;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.subsystem.audio.sample.PcmSource;
import micropolisj.subsystem.audio.sample.Ramp;
import micropolisj.subsystem.audio.sample.SoftKnee;
import micropolisj.subsystem.audio.sample.StereoAudio;

/**
 * Mixes the pieces that play into the samples of the audio line, with their fades and levels. It
 * knows no device and no clock: time passes as far as it is asked to mix. Confined to one thread.
 * The listeners are called while it mixes, so they must not call it.
 */
final class MusicMixer implements AutoCloseable {

  /** How fast the oldest piece leaves when a third one starts. */
  private static final Duration HURRIED = Duration.ofMillis(100);

  /**
   * Keeps two pieces that cross below full scale. A single one, mastered to a true peak of at most
   * -1 dBTP, stays below the knee.
   */
  private static final SoftKnee KNEE = new SoftKnee(0.9f, 1);

  private final List<Voice> voices = new ArrayList<>();
  private final Ramp transport = new Ramp(1);

  @Getter private final MusicLevels levels = new MusicLevels();

  /**
   * Starts a piece and fades it in. A piece that plays is left alone, so that its end rings out
   * under the new one.
   */
  void start(List<PcmSource> layers, Duration fadeIn, MusicListener listener) {
    if (isEmpty()) {
      // the piece before may have ended in the middle of a dip, whose time stood still since then
      levels.settle();
    }
    // at most one older piece goes on beside the new one; any older one makes room
    List<Voice> playing = voices.stream().filter(voice -> !voice.isLeaving()).toList();
    playing.stream()
        .limit(Math.max(0, playing.size() - 1))
        .forEach(voice -> voice.fadeOut(StereoAudio.fadeFrames(HURRIED)));
    voices.add(new Voice(layers, listener, StereoAudio.fadeFrames(fadeIn)));
    discardInaudible();
  }

  void fadeOut(Duration length) {
    voices.forEach(voice -> voice.fadeOut(StereoAudio.fadeFrames(length)));
    discardInaudible();
  }

  void pause(Duration fade) {
    transport.moveTo(0, StereoAudio.fadeFrames(fade));
  }

  void resume(Duration fade) {
    transport.moveTo(1, StereoAudio.fadeFrames(fade));
  }

  void setLayerLevels(List<Double> layerLevels, Duration fade) {
    if (!voices.isEmpty()) {
      voices.get(voices.size() - 1).setLayerLevels(layerLevels, StereoAudio.fadeFrames(fade));
    }
  }

  /** Whether no piece is left. */
  boolean isEmpty() {
    return voices.isEmpty();
  }

  /** Whether the pause has faded out, so that there is nothing to write until it ends. */
  boolean isHeld() {
    return transport.getTarget() == 0 && transport.getFramesLeft() == 0;
  }

  /** Writes the next frames, left and right samples in turn. */
  void mix(float... out) {
    int frames = out.length / StereoAudio.CHANNELS;
    // a pause stops the pieces on the frame where its fade ends
    int playing = transport.getTarget() == 0 ? Math.min(frames, transport.getFramesLeft()) : frames;
    Arrays.fill(out, 0);
    voices.forEach(voice -> voice.addTo(out, playing));
    for (int i = 0; i < playing; i++) {
      float gain = (float) (transport.next() * levels.next());
      out[2 * i] = KNEE.limit(out[2 * i] * gain);
      out[2 * i + 1] = KNEE.limit(out[2 * i + 1] * gain);
    }
    voices.forEach(Voice::report);
    discard(Voice::isOver);
    discardInaudible();
  }

  /** Jumps to where the fade of a pause leads, while nothing plays that could click. */
  void settle() {
    transport.settle();
    levels.settle();
    discardInaudible();
  }

  /** Discards the pieces that are faded out; while held, a fade-out is never heard to its end. */
  private void discardInaudible() {
    discard(isHeld() ? Voice::isLeaving : Voice::isSilenced);
  }

  private void discard(Predicate<Voice> over) {
    voices.stream().filter(over).forEach(Voice::close);
    voices.removeIf(over);
  }

  /** Discards all pieces at once. */
  @Override
  public void close() {
    discard(voice -> true);
  }
}
