// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.layout;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * A part of the main window beside the map that the player folds away and back with the arrow of
 * its divider, as the tools, the graphs and the side panel. A resizable part keeps the length it
 * was dragged to; a part of fixed size only folds when it is dragged more than halfway towards
 * folding, and keeps its size otherwise. Lengths are in pixels along the divider axis.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class FoldingPart {
  private static final int NOT_CHOSEN = -1;

  private final boolean keepsLength;

  /** Whether the part is folded away. */
  @Getter private boolean folded;

  // whether the window was too small for the part when it was last fitted
  private boolean crowded;

  // whether the part is folded only to make room, so that it comes back when there is room again
  private boolean foldedForRoom;

  // the length the player dragged a resizable part to, or NOT_CHOSEN for its preferred length
  private int chosenLength = NOT_CHOSEN;

  private final List<Runnable> listeners = new ArrayList<>();

  /** A part that the player can resize, as the side panel. */
  public static FoldingPart resizable() {
    return new FoldingPart(/* keepsLength= */ false);
  }

  /** A resizable part that is folded until the player asks for it, as the graphs. */
  public static FoldingPart foldedAtFirst() {
    FoldingPart part = resizable();
    part.toggle();
    return part;
  }

  /** A part that keeps its preferred length and only folds, as the tools. */
  public static FoldingPart fixedSize() {
    return new FoldingPart(/* keepsLength= */ true);
  }

  /** Whether the player can give the part another length than its preferred one. */
  public boolean isResizable() {
    return !keepsLength;
  }

  /** Folds the part away, or gives a folded part its length back. */
  public void toggle() {
    folded = !folded;
    foldedForRoom = false;
    changed();
  }

  /**
   * Makes room in a window that became too small for the part, and brings the part back when the
   * window has room for it again. A player who folds or unfolds it meanwhile keeps that choice.
   */
  public void fitWindow(boolean crowded) {
    if (crowded == this.crowded) {
      return;
    }
    this.crowded = crowded;
    boolean wasFolded = folded;
    if (crowded && !folded) {
      folded = true;
      foldedForRoom = true;
    } else if (!crowded && foldedForRoom) {
      folded = false;
      foldedForRoom = false;
    }
    if (folded != wasFolded) {
      changed();
    }
  }

  /** Follows the divider, which the player dragged so that the part would be this long. */
  public void dragTo(int length, int preferredLength) {
    foldedForRoom = false;
    if (keepsLength) {
      folded = length * 2 < preferredLength;
    } else if (length <= 0) {
      folded = true;
    } else {
      folded = false;
      chosenLength = length;
    }
    changed();
  }

  /** Calls the listener whenever the part is folded, unfolded or dragged; the result stops it. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void changed() {
    List.copyOf(listeners).forEach(Runnable::run);
  }

  /** How long the part is shown, when it would like to be {@code preferredLength} long. */
  public int shownLength(int preferredLength, int availableLength) {
    if (folded) {
      return 0;
    }
    int length = chosenLength == NOT_CHOSEN ? preferredLength : chosenLength;
    return Math.max(0, Math.min(length, availableLength));
  }
}
