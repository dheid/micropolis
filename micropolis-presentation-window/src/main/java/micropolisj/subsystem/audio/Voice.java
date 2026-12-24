package micropolisj.subsystem.audio;

import java.util.Arrays;
import java.util.List;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.subsystem.audio.sample.PcmSource;
import micropolisj.subsystem.audio.sample.Ramp;
import micropolisj.subsystem.audio.sample.StereoAudio;

/** A piece that plays: its layers, which run in step, and its fade. */
final class Voice implements AutoCloseable {

  /** As much is decoded ahead as the next piece needs to overlap this one. */
  private static final int AHEAD = StereoAudio.frames(MusicOutput.CROSSFADE);

  /** How much faster than it plays a piece is decoded until it is far enough ahead. */
  private static final int DECODING_SPEED = 4;

  private final List<Layer> layers;
  private final MusicListener listener;
  private final Ramp position = new Ramp(0);
  private float[] layerSamples = new float[0];
  private float[] sum = new float[0];
  private final boolean singleFile;
  private boolean announced;

  /** Starts silent and fades in over so many frames. */
  Voice(List<PcmSource> sources, MusicListener listener, int fadeIn) {
    this.layers = sources.stream().map(source -> new Layer(source, AHEAD)).toList();
    this.listener = listener;
    this.singleFile = sources.size() == 1;
    position.moveTo(1, fadeIn);
  }

  /** Fades out from the level reached, never slower than a fade-out that already runs. */
  void fadeOut(int frames) {
    position.moveTo(0, isLeaving() ? Math.min(frames, position.getFramesLeft()) : frames);
  }

  void setLayerLevels(List<Double> levels, int frames) {
    if (singleFile) {
      return;
    }
    for (int i = 0; i < Math.min(levels.size(), layers.size()); i++) {
      layers.get(i).level().moveTo(levels.get(i), frames);
    }
  }

  /** Adds the next frames of the piece to those of the output. */
  void addTo(float[] out, int frames) {
    if (sum.length < out.length) {
      sum = new float[out.length];
      layerSamples = new float[out.length];
    }
    Arrays.fill(sum, 0);
    for (Layer layer : layers) {
      add(layer, frames);
    }
    for (int i = 0; i < frames; i++) {
      // a quarter of a sine, so that two pieces that cross keep the power of one
      float gain = (float) Math.sin(position.next() * Math.PI / 2);
      out[2 * i] += sum[2 * i] * gain;
      out[2 * i + 1] += sum[2 * i + 1] * gain;
    }
  }

  private void add(Layer layer, int frames) {
    layer.audio().fill(DECODING_SPEED * frames);
    int count = layer.audio().read(layerSamples, frames);
    for (int i = 0; i < frames; i++) {
      float level = (float) layer.level().next();
      if (i < count) {
        sum[2 * i] += layerSamples[2 * i] * level;
        sum[2 * i + 1] += layerSamples[2 * i + 1] * level;
      }
    }
  }

  /** Tells the listener how far the piece is, unless the piece is being faded out. */
  void report() {
    if (isLeaving()) {
      return;
    }
    if (!announced && layers.stream().allMatch(layer -> layer.audio().isExhausted())) {
      announced = true;
      listener.endingSoon();
    }
    if (isPlayedOut()) {
      listener.ended();
    }
  }

  boolean isLeaving() {
    return position.getTarget() == 0;
  }

  private boolean isPlayedOut() {
    return layers.stream().allMatch(layer -> layer.audio().isFinished());
  }

  /** Whether the piece is faded out, so that it can be discarded. */
  boolean isSilenced() {
    return isLeaving() && position.getFramesLeft() == 0;
  }

  boolean isOver() {
    return isPlayedOut() || isSilenced();
  }

  @Override
  public void close() {
    layers.forEach(layer -> layer.audio().close());
  }
}
