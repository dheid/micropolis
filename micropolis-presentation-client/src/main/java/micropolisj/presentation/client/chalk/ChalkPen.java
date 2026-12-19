package micropolisj.presentation.client.chalk;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/**
 * The chalk or the eraser in the hand of the player, which draws on a {@link ChalkBoard} or erases
 * from it between being put down and lifted.
 */
@RequiredArgsConstructor
public final class ChalkPen {
  private final ChalkBoard board;
  private @Nullable MicropolisTool inHand;
  // the tool of the stroke under way, which it keeps when a key takes up another one
  private @Nullable MicropolisTool stroke;

  /** Takes up the tool that the player chose, or none. */
  public void take(@Nullable MicropolisTool tool) {
    inHand = tool == MicropolisTool.CHALK || tool == MicropolisTool.ERASER ? tool : null;
  }

  /** Whether the chosen tool draws or erases chalk. */
  public boolean isInHand() {
    return inHand != null;
  }

  /** Whether a stroke of the chalk or the eraser is under way. */
  public boolean isDown() {
    return stroke != null;
  }

  /** Starts a stroke at that place; without chalk or eraser in hand nothing happens. */
  public void down(ChalkPoint at) {
    stroke = inHand;
    if (stroke == MicropolisTool.CHALK) {
      board.begin(at);
    } else if (stroke == MicropolisTool.ERASER) {
      board.eraseAt(at);
    }
  }

  /** Carries the stroke on to that place. */
  public void moveTo(ChalkPoint at) {
    if (stroke == MicropolisTool.CHALK) {
      board.extend(at);
    } else if (stroke == MicropolisTool.ERASER) {
      board.eraseAt(at);
    }
  }

  /** Ends the stroke. */
  public void lift() {
    stroke = null;
  }

  /** Ends the stroke and takes away the line it drew; what was erased stays erased. */
  public void discard() {
    if (stroke == MicropolisTool.CHALK) {
      board.discardNewest();
    }
    lift();
  }
}
