package micropolisj.presentation.client.audio;

import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import micropolisj.foundation.audio.SoundFamily;

/**
 * What the interface sounds like: a click for buttons and menu entries, a tick for switches and
 * other settings, and a step up or down as a dialog opens or closes. Only the modern set has the
 * files, so the classic mode stays as it was. The player can switch these off without silencing the
 * other sounds, and without "Sound" they are silent too.
 *
 * <p>One action of the player makes one sound: where it opens or closes a dialog or has a name
 * spoken, that is heard in place of the click.
 */
public final class InterfaceSounds {
  private static final NamedSound BUTTON_CLICK = new NamedSound("ui-click", SoundFamily.INTERFACE);
  private static final NamedSound SWITCH_TICK = new NamedSound("ui-toggle", SoundFamily.INTERFACE);
  private static final NamedSound OPENED = new NamedSound("ui-dialog-open", SoundFamily.INTERFACE);
  private static final NamedSound CLOSED = new NamedSound("ui-dialog-close", SoundFamily.INTERFACE);

  // one name for opening and closing, so that a dialog that makes way for another is heard once
  private static final NamedSound ANY_DIALOG = new NamedSound("ui-dialog", SoundFamily.INTERFACE);

  private final CitySounds sounds;
  private final BooleanSupplier enabled;
  private final SoundPacing dialogs;

  /**
   * @param sounds plays them, at the volume of the effects and only while "Sound" is on
   * @param enabled whether the player wants to hear the interface
   * @param milliseconds a clock that never goes backwards
   */
  public InterfaceSounds(CitySounds sounds, BooleanSupplier enabled, LongSupplier milliseconds) {
    this.sounds = sounds;
    this.enabled = enabled;
    this.dialogs = new SoundPacing(milliseconds);
  }

  /** Runs what a button or a menu entry does and then lets it click. */
  public void click(Runnable action) {
    answer(action, BUTTON_CLICK);
  }

  /** Runs what a switch or another choice of a setting does and then lets it tick. */
  public void toggle(Runnable action) {
    answer(action, SWITCH_TICK);
  }

  public void dialogOpened() {
    changeDialog(OPENED);
  }

  public void dialogClosed() {
    changeDialog(CLOSED);
  }

  // the action first, because the sound must never delay it, and it may make a sound of its own
  private void answer(Runnable action, NamedSound sound) {
    int before = sounds.getPlayedCount();
    action.run();
    if (sounds.getPlayedCount() == before) {
      play(sound);
    }
  }

  private void changeDialog(NamedSound sound) {
    if (dialogs.letsThrough(ANY_DIALOG)) {
      play(sound);
    }
  }

  private void play(NamedSound sound) {
    if (enabled.getAsBoolean()) {
      sounds.play(sound, /* location= */ null);
    }
  }
}
