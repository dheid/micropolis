package micropolisj.presentation.playtest;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;

/** Writes raw frames as an H.264 video, which the external program ffmpeg encodes. */
final class VideoEncoder implements AutoCloseable {

  private final Process process;
  private final OutputStream frames;

  VideoEncoder(
      Function<List<String>, Process> starter,
      Path file,
      int width,
      int height,
      int framesPerSecond) {
    process =
        starter.apply(
            List.of(
                "ffmpeg",
                "-loglevel",
                "error",
                "-y",
                "-f",
                "rawvideo",
                "-pixel_format",
                "bgra",
                "-video_size",
                width + "x" + height,
                "-framerate",
                Integer.toString(framesPerSecond),
                "-i",
                "-",
                "-c:v",
                "libx264",
                "-preset",
                "slow",
                "-crf",
                "16",
                "-pix_fmt",
                "yuv420p",
                "-movflags",
                "+faststart",
                file.toString()));
    frames = process.getOutputStream();
  }

  /** Starts a program, whose errors go to the errors of this one. */
  static Process start(List<String> command) {
    try {
      return new ProcessBuilder(command)
          .redirectOutput(ProcessBuilder.Redirect.DISCARD)
          .redirectError(ProcessBuilder.Redirect.INHERIT)
          .start();
    } catch (IOException e) {
      throw new UncheckedIOException("films need ffmpeg on the PATH", e);
    }
  }

  /** Adds a frame: the pixels row by row, four bytes each in the order blue, green, red, alpha. */
  void write(byte[] frame) {
    try {
      frames.write(frame);
    } catch (IOException e) {
      throw new UncheckedIOException("ffmpeg takes no more frames", e);
    }
  }

  /** Ends the video and waits for the encoder to have written it. */
  void finish() throws IOException {
    frames.close();
    int exitCode = process.onExit().join().exitValue();
    if (exitCode != 0) {
      throw new IOException("ffmpeg failed with exit code " + exitCode);
    }
  }

  /** Stops the encoder if it was not finished. */
  @Override
  public void close() {
    if (process.isAlive()) {
      process.destroy();
    }
  }
}
