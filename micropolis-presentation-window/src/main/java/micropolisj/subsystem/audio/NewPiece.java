package micropolisj.subsystem.audio;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.subsystem.audio.sample.Mp3PcmSource;
import micropolisj.subsystem.audio.sample.PcmSource;

/**
 * A piece that is to start: its files are opened on the thread that mixes, so that the caller reads
 * nothing. A file that cannot be played is logged and the piece left out.
 */
record NewPiece(List<URL> files, Duration fadeIn, MusicListener listener)
    implements Consumer<MusicMixer> {
  private static final Logger LOG = System.getLogger(NewPiece.class.getName());

  @Override
  public void accept(MusicMixer mixer) {
    List<PcmSource> sources = new ArrayList<>(files.size());
    try {
      for (URL file : files) {
        sources.add(Mp3PcmSource.open(file));
      }
      mixer.start(sources, fadeIn, listener);
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Cannot play " + files, e);
      sources.forEach(PcmSource::close);
    }
  }
}
