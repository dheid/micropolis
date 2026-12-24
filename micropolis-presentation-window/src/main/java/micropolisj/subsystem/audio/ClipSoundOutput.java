package micropolisj.subsystem.audio;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.net.URL;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundOutput;

/** Plays sounds, WAV and MP3 files, on the audio device of the computer. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class ClipSoundOutput implements SoundOutput {
  private static final Logger LOG = System.getLogger(ClipSoundOutput.class.getName());
  private static final String CANNOT_PLAY = "Cannot play ";
  private static final int BYTES_PER_SAMPLE = 2;

  // the sound system reports the end of a clip on its own thread
  private final Set<Clip> playing = ConcurrentHashMap.newKeySet();
  // counts the calls of stopAll, so that a sound that was still being decoded stays silent
  private final AtomicInteger stops = new AtomicInteger();
  // keeps a clip from starting while the others are being stopped
  private final Lock starting = new ReentrantLock();
  // decoding an MP3 file takes too long for the thread that asks for the sound
  private final Executor decoder;

  public ClipSoundOutput() {
    this(new CompletableFuture<>().defaultExecutor());
  }

  @Override
  public void stopAll() {
    starting.lock();
    try {
      stops.incrementAndGet();
      // stopping a clip lets its listener close and forget it
      playing.forEach(Clip::stop);
    } finally {
      starting.unlock();
    }
  }

  @Override
  public void play(URL audioFile) {
    int asked = stops.get();
    if (audioFile.getPath().endsWith(".mp3")) {
      decoder.execute(() -> playMp3(audioFile, asked));
    } else {
      playWave(audioFile, asked);
    }
  }

  @SuppressWarnings("PMD.CloseResource") // the clip closes itself when it has finished
  private void playWave(URL audioFile, int asked) {
    try (AudioInputStream audio = AudioSystem.getAudioInputStream(audioFile)) {
      Clip clip = newClip();
      clip.open(audio);
      start(clip, asked);
    } catch (IOException
        | LineUnavailableException
        | UnsupportedAudioFileException
        | IllegalArgumentException e) {
      LOG.log(Level.ERROR, CANNOT_PLAY + audioFile, e);
    }
  }

  @SuppressWarnings("PMD.CloseResource") // the clip closes itself when it has finished
  private void playMp3(URL audioFile, int asked) {
    try {
      float[] samples = Mp3Effect.decode(audioFile);
      byte[] bytes = new byte[samples.length * BYTES_PER_SAMPLE];
      int length = new PcmEncoder(BYTES_PER_SAMPLE).encode(samples, bytes);
      Clip clip = newClip();
      clip.open(
          new AudioFormat(
              StereoAudio.SAMPLE_RATE,
              BYTES_PER_SAMPLE * Byte.SIZE,
              StereoAudio.CHANNELS,
              /* signed= */ true,
              /* bigEndian= */ false),
          bytes,
          0,
          length);
      start(clip, asked);
    } catch (IOException | LineUnavailableException | IllegalArgumentException e) {
      LOG.log(Level.ERROR, CANNOT_PLAY + audioFile, e);
    }
  }

  private Clip newClip() throws LineUnavailableException {
    Clip clip = AudioSystem.getClip();
    clip.addLineListener(event -> {
      if (event.getType().equals(LineEvent.Type.STOP)) {
        event.getLine().close();
        playing.remove(clip);
      }
    });
    return clip;
  }

  private void start(Clip clip, int asked) {
    starting.lock();
    try {
      if (asked == stops.get()) {
        playing.add(clip);
        clip.start();
      } else {
        clip.close();
      }
    } finally {
      starting.unlock();
    }
  }
}
