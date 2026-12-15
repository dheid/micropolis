// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window.secret;

import java.awt.Component;
import java.awt.KeyEventDispatcher;
import java.awt.event.KeyEvent;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.text.JTextComponent;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.secret.Secret;

/**
 * Notices when the player has stumbled over a secret. It only watches what the player does and
 * reads the city, so the simulation never notices anything.
 */
@RequiredArgsConstructor
public final class SecretFinder implements KeyEventDispatcher {
  private static final String WORD = "fund";
  private static final int QUERIES_OF_A_STARE = 7;

  private final Consumer<Secret> found;
  private String recentCharacters = "";
  private int queriedX;
  private int queriedY;
  private int queries;

  /** Watches the typed characters without taking them away from anyone. */
  @Override
  public boolean dispatchKeyEvent(KeyEvent event) {
    if (event.getID() == KeyEvent.KEY_TYPED && !isTextInput(event.getComponent())) {
      typed(String.valueOf(event.getKeyChar()).toLowerCase(Locale.ROOT));
    }
    return false;
  }

  // the news ticker is a text component too, but nobody writes into it
  private static boolean isTextInput(Component component) {
    return component instanceof JTextComponent text && text.isEditable();
  }

  private void typed(String character) {
    String all = recentCharacters + character;
    recentCharacters = all.substring(Math.max(0, all.length() - WORD.length()));
    if (WORD.equals(recentCharacters)) {
      recentCharacters = "";
      found.accept(Secret.FUND_WORD);
    }
  }

  /** The player asked about the tile at the given position. */
  public void queried(int x, int y) {
    queries = x == queriedX && y == queriedY ? queries + 1 : 1;
    queriedX = x;
    queriedY = y;
    if (queries == QUERIES_OF_A_STARE) {
      queries = 0;
      found.accept(Secret.STARED_AT_LOT);
    }
  }

  /** Looks at the city from time to time. */
  public void scanned(TileView city) {
    boolean stadium = false;
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        int tile = city.getTile(x, y);
        if (TileConstants.isResidentialZoneAny(tile)) {
          return;
        }
        stadium |= tile == TileConstants.STADIUM || tile == TileConstants.FULLSTADIUM;
      }
    }
    if (stadium) {
      found.accept(Secret.LONELY_STADIUM);
    }
  }
}
