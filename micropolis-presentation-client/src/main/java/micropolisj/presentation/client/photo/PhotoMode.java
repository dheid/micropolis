package micropolisj.presentation.client.photo;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * Photo mode: whether it is on and what the player chose for the picture. The window draws only the
 * map while it is on, and listeners learn of each change.
 */
public final class PhotoMode {
  private final List<Runnable> listeners = new ArrayList<>();
  @Getter private boolean active;
  @Getter private final PhotoChoices choices = new PhotoChoices(this::changed);
  @Getter private boolean saving;
  @Getter private String status = "";
  @Setter private Runnable saver = () -> {};

  /** Shows only the map; the text of the last picture is forgotten. */
  public void enter() {
    if (!active) {
      active = true;
      status = "";
      changed();
    }
  }

  /** Shows the whole window again. */
  public void leave() {
    if (active) {
      active = false;
      changed();
    }
  }

  public void toggle() {
    if (active) {
      leave();
    } else {
      enter();
    }
  }

  /** Leaves the mode on the Escape key; whether it was on, so that the key is used up. */
  public boolean escape() {
    boolean wasActive = active;
    leave();
    return wasActive;
  }

  /** Marks a picture as being saved, so that the button cannot start a second one. */
  public void startSaving() {
    saving = true;
    changed();
  }

  /** Ends saving and shows {@code text} about how it went. */
  public void finishSaving(String text) {
    saving = false;
    status = text;
    changed();
  }

  /** Starts saving a picture, if something was set to do it. */
  public void save() {
    saver.run();
  }

  /** Calls {@code listener} on each change; the result stops that. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void changed() {
    List.copyOf(listeners).forEach(Runnable::run);
  }
}
