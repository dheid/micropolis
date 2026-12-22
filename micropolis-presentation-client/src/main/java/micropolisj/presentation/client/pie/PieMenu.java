package micropolisj.presentation.client.pie;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * Chooses tools with pie menus: click and click, or press, stroke towards a tool and release.
 * Positions are pixels of the map.
 */
public final class PieMenu {
  private final PiePopup popup;
  private final PieStroke stroke;
  private final BooleanSupplier enabled;
  private final Consumer<MicropolisTool> onChoose;

  private boolean held;

  public PieMenu(
      PieArea map,
      Scheduler scheduler,
      BooleanSupplier enabled,
      Predicate<MicropolisTool> offers,
      Consumer<MicropolisTool> onChoose) {
    this.popup = new PiePopup(map, scheduler, offers);
    this.stroke = new PieStroke(popup);
    this.enabled = enabled;
    this.onChoose = onChoose;
  }

  /** Whether the player wants the pie menu on the secondary button. */
  public boolean isEnabled() {
    return enabled.getAsBoolean();
  }

  /** The open menu, empty while none is. */
  public Optional<PieView> view() {
    return popup.view();
  }

  /** Calls {@code subscriber} after every change of the {@link #view()}; the result ends it. */
  public Runnable subscribe(Runnable subscriber) {
    return popup.subscribe(subscriber);
  }

  /** How many pixels of the map a dp of the menu takes. */
  public void scaleTo(double scale) {
    popup.scaleTo(scale);
  }

  /** A button was pressed: posts the first menu, or starts the click on the open one. */
  public void press(int x, int y) {
    held = true;
    if (view().isEmpty()) {
      stroke.setStroking(true);
      stroke.post(PieKind.TOOL, x, y);
    } else {
      popup.highlight(stroke.slotAt(x, y));
    }
  }

  /** The pointer moved. */
  public void move(int x, int y) {
    popup.restartDelay();
    popup.highlight(stroke.slotAt(x, y));
  }

  /** The button was released over an entry, or over the middle. */
  public void release(int x, int y) {
    if (!held) {
      return;
    }
    held = false;
    int slot = stroke.slotAt(x, y);
    if (slot >= 0) {
      choose(slot, x, y);
    } else if (stroke.isStroking()) {
      stroke.setStroking(false);
      popup.reveal();
    } else {
      cancel();
    }
  }

  void highlight(int slot) {
    popup.highlight(slot);
  }

  /** Takes the entry {@code slot}: opens its submenu at ({@code x}, {@code y}) or uses its tool. */
  public void choose(int slot, int x, int y) {
    view()
        .ifPresent(open -> {
          PieSlot chosen = open.slots().get(slot);
          PieKind submenu = chosen.submenu();
          MicropolisTool tool = chosen.tool();
          if (submenu != null) {
            stroke.post(submenu, x, y);
          } else if (tool != null) {
            cancel();
            onChoose.accept(tool);
          }
        });
  }

  /** Closes the menu without choosing. */
  public void cancel() {
    stroke.setStroking(false);
    held = false;
    popup.close();
  }
}
