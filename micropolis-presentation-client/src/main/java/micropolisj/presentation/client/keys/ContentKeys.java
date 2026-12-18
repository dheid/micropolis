package micropolisj.presentation.client.keys;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import micropolisj.gameplay.setting.Speed;

/** The keys of the main window that have no menu item of their own. */
public final class ContentKeys {
  private final Map<Shortcut, Runnable> bindings = new HashMap<>();

  /**
   * @param zoom steps the zoom by one level in the given direction
   * @param escape cancels what is going on
   * @param pause pauses the simulation
   * @param chooseSpeed the speed keys of the main row and the number pad
   */
  public ContentKeys(
      IntConsumer zoom, Runnable escape, Runnable pause, Consumer<Speed> chooseSpeed) {
    bind("main.zoom_in", () -> zoom.accept(1));
    bind("main.zoom_out", () -> zoom.accept(-1));
    bind("main.escape", escape);
    bind("main.pause", pause);
    for (Speed speed : Speed.values()) {
      bind("main.speed." + speed.name(), () -> chooseSpeed.accept(speed));
    }
  }

  private void bind(String name, Runnable body) {
    for (Shortcut shortcut : Shortcut.parseAll(STRINGS.getString(name + ".shortcut"))) {
      bindings.put(shortcut, body);
    }
  }

  /** Runs what the key does; whether it does anything. */
  public boolean pressed(Shortcut press) {
    Runnable body = bindings.get(press);
    if (body == null) {
      return false;
    }
    body.run();
    return true;
  }
}
