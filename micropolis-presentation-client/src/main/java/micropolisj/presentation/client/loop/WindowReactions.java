package micropolisj.presentation.client.loop;

import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;

/**
 * How the game reacts to its main window: it starts once the window shows, closes it only when the
 * player may discard the city, pauses while nobody watches, and lets go of what the window no
 * longer sees once another window is active.
 */
@RequiredArgsConstructor
public final class WindowReactions implements WindowEvents {
  /** Continues the last city or asks what to play. */
  private final Runnable start;

  /** Asks whether the city may go, saving it if the player wants. */
  private final Supplier<CompletionStage<Boolean>> mayDiscard;

  /** Stores the placement of the window and closes it. */
  private final Runnable close;

  /** Lets go of held keys and shows what changed while the window was in the background. */
  private final Runnable deactivated;

  /** Follows the bounds of the window. */
  private final Runnable moved;

  private final IdlePause idle;

  @Override
  public void shown() {
    start.run();
  }

  @Override
  public void closeRequested() {
    mayDiscard
        .get()
        .thenAccept(discard -> {
          if (discard) {
            close.run();
          }
        });
  }

  @Override
  public void activeChanged(boolean active) {
    if (!active) {
      deactivated.run();
    }
  }

  @Override
  public void foregroundChanged(boolean foreground) {
    idle.setInForeground(foreground);
  }

  @Override
  public void minimizedChanged(boolean minimized) {
    idle.setMinimized(minimized);
  }

  @Override
  public void boundsChanged() {
    moved.run();
  }
}
