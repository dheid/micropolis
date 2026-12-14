// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gui.panel;

import java.util.ResourceBundle;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.StyledDocument;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.gui.text.LocalizedBundle;

/** Scrolling list of the messages to the player. */
public final class MessagesPane extends JTextPane {
  private static final ResourceBundle CITY_MESSAGE_STRINGS =
      new LocalizedBundle("strings.CityMessages");

  public MessagesPane() {
    setEditable(false);
  }

  public void appendCityMessage(MicropolisMessage message) {
    append(CITY_MESSAGE_STRINGS.getString(message.name()));
  }

  /** Removes all messages, for example when another city is played. */
  public void clear() {
    setText("");
  }

  /** Adds a line in the language of the player. */
  public void append(String messageText) {
    try {
      StyledDocument doc = getStyledDocument();
      if (doc.getLength() != 0) {
        doc.insertString(doc.getLength(), "\n", null);
      }
      doc.insertString(doc.getLength(), messageText, null);
    } catch (BadLocationException e) {
      throw new IllegalStateException("unexpected", e);
    }
  }
}
