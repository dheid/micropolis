package micropolisj.presentation.client.audio;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import lombok.Getter;
import micropolisj.foundation.audio.SoundCue;
import micropolisj.foundation.audio.SoundOutput;
import micropolisj.foundation.map.CityRect;

/**
 * The crowd of a village with made up files of the modern set, unless a test brings its own. The
 * clock only moves from step to step, so that the pacing of the sounds applies within one.
 */
@Getter
class CrowdFixture {
  private final List<SoundCue> cues = new ArrayList<>();
  private final AtomicReference<SoundSet> set = new AtomicReference<>(SoundSet.modern());
  private final AtomicReference<CityMood> mood =
      new AtomicReference<>(new CityMood(/* surveyed= */ true, 50, 0, 0, 7));
  private final AtomicLong clock = new AtomicLong();
  private final CitySounds sounds;
  private final CrowdReactions crowd;

  CrowdFixture() {
    this(MessageSoundsFixture::madeUp);
  }

  CrowdFixture(BiFunction<SoundSet, String, List<URL>> files) {
    sounds =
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
            new SoundChoices(() -> true, () -> true, () -> 80, set::get),
            any -> true,
            new SoundStage(() -> new CityRect(0, 0, 40, 30)),
            new SoundRepeats(new SoundPacing(clock::get), new SoundVariants(files, new Random(0))));
    crowd = new CrowdReactions(sounds, mood::get);
  }

  /** The survey of that week says so, and the simulation steps. */
  void approve(int approval, int week) {
    // long enough after the step before that no sound is paced away
    clock.addAndGet(60_000);
    mood.set(
        new CityMood(
            /* surveyed= */ true, approval, mood.get().sizeClass(), week, mood.get().taxRate()));
    crowd.stepped();
  }

  /** The player changes the tax rate in the budget window and closes it. */
  void tax(int from, int to) {
    choose(from);
    Runnable closed = crowd.budgetOpened();
    choose(to);
    closed.run();
  }

  void choose(int taxRate) {
    CityMood now = mood.get();
    mood.set(new CityMood(now.surveyed(), now.approval(), now.sizeClass(), now.week(), taxRate));
  }

  void grow(int sizeClass) {
    CityMood now = mood.get();
    mood.set(new CityMood(now.surveyed(), now.approval(), sizeClass, now.week(), now.taxRate()));
  }

  /** The files that were played, without the folder of the modern set. */
  List<String> played() {
    return cues.stream().map(cue -> cue.file().getPath().replace("/modern/", "")).toList();
  }
}
