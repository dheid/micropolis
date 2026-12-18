// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs actions when the window it listens to is closing, closed or deactivated, so that the parts
 * of the window need no listener class each.
 */
final class WindowHooks extends WindowAdapter {
  private final List<Runnable> closingActions = new ArrayList<>();
  private final List<Runnable> closedActions = new ArrayList<>();
  private final List<Runnable> deactivatedActions = new ArrayList<>();

  /** Runs the action when the player asks to close the window. */
  void onClosing(Runnable action) {
    closingActions.add(action);
  }

  /** Runs the action after the window was closed. */
  void onClosed(Runnable action) {
    closedActions.add(action);
  }

  /** Runs the action when another window becomes the active one. */
  void onDeactivated(Runnable action) {
    deactivatedActions.add(action);
  }

  @Override
  public void windowClosing(WindowEvent event) {
    closing();
  }

  @Override
  public void windowClosed(WindowEvent event) {
    closed();
  }

  @Override
  public void windowDeactivated(WindowEvent event) {
    deactivated();
  }

  void closing() {
    closingActions.forEach(Runnable::run);
  }

  void closed() {
    closedActions.forEach(Runnable::run);
  }

  void deactivated() {
    deactivatedActions.forEach(Runnable::run);
  }
}
