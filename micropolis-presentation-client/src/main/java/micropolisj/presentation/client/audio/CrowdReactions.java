package micropolisj.presentation.client.audio;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.audio.SoundFamily;
import micropolisj.gameplay.event.MicropolisMessage;

/**
 * The cheering and booing of the citizens: at a changed tax rate, at a very high or very low
 * approval of the mayor and at the end of a scenario. A village has a handful of voices, a city
 * many. Only the modern set has the files, so the classic mode stays as it was.
 */
@RequiredArgsConstructor
public final class CrowdReactions {
  /**
   * From the size class "city" on, more than 10,000 inhabitants, the crowd is large: the classes
   * below are village and town, and later ones are too rarely reached to be heard.
   */
  private static final int LARGE_FROM = 2;

  /** A rise of the tax rate by up to so many points is grumbled at, a larger one booed. */
  private static final int GRUMBLED_RISE = 2;

  private final CitySounds sounds;
  private final Supplier<CityMood> city;
  private final ApprovalWatch approval = new ApprovalWatch();

  /** The simulation has taken steps. */
  public void stepped() {
    CityMood mood = city.get();
    if (mood.surveyed()) {
      approval.observe(mood).ifPresent(this::play);
    }
  }

  /** Another city is played now, or an earlier moment of this one. */
  public void cityReplaced() {
    approval.forget();
  }

  /** The city reports news. */
  public void received(MicropolisMessage message) {
    if (message == MicropolisMessage.SCENARIO_WON) {
      play(CrowdVoice.CHEER);
    } else if (message == MicropolisMessage.SCENARIO_LOST) {
      play(CrowdVoice.GRUMBLE);
    }
  }

  /** The budget window opens; run the result once it is closed. */
  public Runnable budgetOpened() {
    int before = city.get().taxRate();
    return () -> taxesRaised(city.get().taxRate() - before);
  }

  private void taxesRaised(int points) {
    if (points < 0) {
      play(CrowdVoice.CHEER);
    } else if (points > GRUMBLED_RISE) {
      play(CrowdVoice.BOO);
    } else if (points > 0) {
      play(CrowdVoice.GRUMBLE);
    }
  }

  private void play(CrowdVoice voice) {
    boolean large = city.get().sizeClass() >= LARGE_FROM;
    NamedSound own = sound(voice, large);
    // a size without a file of its own is stood in for by the other one
    sounds.play(sounds.isAvailable(own) ? own : sound(voice, !large), /* location= */ null);
  }

  private static NamedSound sound(CrowdVoice voice, boolean large) {
    String size = large ? "-large" : "-small";
    return new NamedSound(voice.file() + size, SoundFamily.NEWS);
  }
}
