package micropolisj.subsystem.audio.sample;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URL;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.JavaLayerException;

/** An MP3 file of 48 kHz, decoded frame by frame with JLayer while it is read. */
public final class Mp3PcmSource implements PcmSource {
  private static final Logger LOG = System.getLogger(Mp3PcmSource.class.getName());

  private final URL file;
  private final InputStream stream;
  private final Bitstream bitstream;
  private final Decoder decoder = new Decoder();
  private Mp3FrameBuffer frame = new Mp3FrameBuffer(/* mono= */ false);
  private int taken;
  private boolean ended;

  private Mp3PcmSource(URL file, InputStream stream) {
    this.file = file;
    this.stream = stream;
    this.bitstream = new Bitstream(stream);
  }

  /**
   * Opens the file and decodes its first frame.
   *
   * @throws IOException if the file cannot be read, or is no MP3 file of 48 kHz
   */
  @SuppressWarnings("PMD.CloseResource") // the source closes the stream
  public static Mp3PcmSource open(URL file) throws IOException {
    InputStream stream = new BufferedInputStream(file.openStream());
    Mp3PcmSource source = new Mp3PcmSource(file, stream);
    try {
      source.decodeFirstFrame();
    } catch (IOException e) {
      source.close();
      throw e;
    }
    return source;
  }

  private void decodeFirstFrame() throws IOException {
    try {
      Header header = bitstream.readFrame();
      if (header == null) {
        throw new IOException("No MP3 frame in " + file);
      }
      frame = new Mp3FrameBuffer(header.mode() == Header.SINGLE_CHANNEL);
      decoder.setOutputBuffer(frame);
      decode(header);
    } catch (JavaLayerException
        | IndexOutOfBoundsException
        | IllegalArgumentException
        | ArithmeticException e) {
      // the decoder trusts its input, so a damaged file fails in many ways
      throw new IOException("Cannot decode " + file, e);
    }
  }

  private void decode(Header header) throws IOException, JavaLayerException {
    if (header.frequency() != StereoAudio.SAMPLE_RATE) {
      throw new IOException(file + " has " + header.frequency() + " Hz instead of 48000 Hz");
    }
    frame.clear_buffer();
    taken = 0;
    decoder.decodeFrame(header, bitstream);
    bitstream.closeFrame();
  }

  @Override
  public int read(float[] target, int offset, int frames) {
    while (taken == frame.getFrames() && !ended) {
      decodeNextFrame();
    }
    if (ended) {
      return -1;
    }
    int count = Math.min(frames, frame.getFrames() - taken);
    frame.copy(taken, target, offset, count);
    taken += count;
    return count;
  }

  private void decodeNextFrame() {
    try {
      Header header = bitstream.readFrame();
      if (header == null) {
        ended = true;
      } else {
        decode(header);
      }
    } catch (IOException
        | JavaLayerException
        | IndexOutOfBoundsException
        | IllegalArgumentException
        | ArithmeticException e) {
      // what was decoded plays on and the piece ends here
      LOG.log(Level.WARNING, file + " breaks off", e);
      ended = true;
    }
  }

  @Override
  public void close() {
    try {
      stream.close();
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Cannot close " + file, e);
    }
  }
}
