package micropolisj.presentation.client.audio;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import lombok.Getter;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/**
 * The sounds of the news with made up files of the modern set, unless a test brings its own; a
 * modern city unless a test says otherwise.
 */
@Getter
class MessageSoundsFixture {
  private final List<SoundCue> cues = new ArrayList<>();
  private final AtomicReference<SoundSet> set = new AtomicReference<>(SoundSet.modern());
  private final AtomicBoolean enabled = new AtomicBoolean(true);
  private final AtomicInteger volume = new AtomicInteger(80);
  private final AtomicLong clock = new AtomicLong();

  /** How long the music was lowered each time. */
  private final List<Duration> musicLowered = new ArrayList<>();

  private final MessageSounds news;

  /** What waits for the event loop to turn. */
  private final Queue<Runnable> waiting = new ArrayDeque<>();

  MessageSoundsFixture() {
    this(MessageSoundsFixture::madeUp);
  }

  MessageSoundsFixture(BiFunction<SoundSet, String, List<URL>> files) {
    news =
        new MessageSounds(
            new CitySounds(
                new SoundOutput() {
                  @Override
                  public void play(SoundCue cue) {
                    cues.add(cue);
                  }

                  @Override
                  public void stopAll() {
                    cues.clear();
                  }
                },
                new SoundChoices(enabled::get, () -> true, volume::get, set::get),
                any -> true,
                new SoundStage(() -> new CityRect(0, 0, 40, 30)),
                new SoundRepeats(
                    new SoundPacing(clock::get), new SoundVariants(files, new Random(0)))),
            waiting::add,
            new MusicalSignals(musicLowered::add, () -> Instant.ofEpochMilli(clock.get())));
  }

  /** The message arrives, long enough after the one before that no sound is paced away. */
  void receive(MicropolisMessage message, int cityTime) {
    receiveAt(message, null, cityTime);
  }

  /** The same for a message with its place. */
  void receiveAt(MicropolisMessage message, @Nullable CityLocation at, int cityTime) {
    clock.addAndGet(60_000);
    news.received(message, at, cityTime);
  }

  /** The engine asks for a sound, long enough after the one before. */
  void engine(Sound sound, CityLocation at, int cityTime) {
    clock.addAndGet(60_000);
    news.engineSound(sound, at, cityTime);
  }

  /** The event loop turns. */
  void turn() {
    while (!waiting.isEmpty()) {
      waiting.remove().run();
    }
  }

  /** The files that were played, as folder and name. */
  List<String> played() {
    return cues.stream().map(cue -> cue.file().getPath().substring(1)).toList();
  }

  static List<URL> madeUp(SoundSet of, String name) {
    if (of.equals(SoundSet.classic())) {
      return List.of();
    }
    try {
      return List.of(URI.create("file:/" + of.folder() + name).toURL());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
