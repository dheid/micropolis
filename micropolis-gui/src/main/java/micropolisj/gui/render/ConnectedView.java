// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.render;

import javax.swing.JScrollPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import lombok.AccessLevel;
import lombok.Getter;

final class ConnectedView implements ChangeListener {
  @Getter(AccessLevel.PACKAGE)
  private final MicropolisDrawingArea view;

  @Getter(AccessLevel.PACKAGE)
  private final JScrollPane scrollPane;

  private final Runnable onScroll;

  ConnectedView(MicropolisDrawingArea view, JScrollPane scrollPane, Runnable onScroll) {
    this.view = view;
    this.scrollPane = scrollPane;
    this.onScroll = onScroll;
    scrollPane.getViewport().addChangeListener(this);
  }

  @Override
  public void stateChanged(ChangeEvent e) {
    onScroll.run();
  }
}
