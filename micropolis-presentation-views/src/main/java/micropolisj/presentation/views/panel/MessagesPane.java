// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.views.panel;

import java.text.MessageFormat;
import java.util.ResourceBundle;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.StyledDocument;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;

/**
 * Scrolling list of the messages to the player. A message that repeats the line before it does not
 * add a line; the line gets a count instead, so the player sees that something happened again.
 */
public final class MessagesPane extends JTextPane {
  private static final ResourceBundle CITY_MESSAGE_STRINGS =
      new LocalizedBundle("strings.CityMessages");

  /** Text of the last line; meaningful only while {@link #repeatCount} is positive. */
  private String lastText = "";

  /** How often {@link #lastText} was added in a row. */
  private int repeatCount;

  /** Document offset where the last line starts. */
  private int lastLineStart;

  public MessagesPane() {
    setEditable(false);
  }

  public void appendCityMessage(MicropolisMessage message) {
    append(CITY_MESSAGE_STRINGS.getString(message.name()));
  }

  /** Removes all messages, for example when another city is played. */
  public void clear() {
    setText("");
    lastText = "";
    repeatCount = 0;
  }

  /** Adds a line in the language of the player, or counts a repeat of the last line. */
  public void append(String messageText) {
    try {
      if (repeatCount > 0 && messageText.equals(lastText)) {
        repeatLastLine();
      } else {
        addLine(messageText);
      }
    } catch (BadLocationException e) {
      throw new IllegalStateException("unexpected", e);
    }
  }

  private void addLine(String messageText) throws BadLocationException {
    StyledDocument doc = getStyledDocument();
    if (doc.getLength() != 0) {
      doc.insertString(doc.getLength(), "\n", null);
    }
    lastLineStart = doc.getLength();
    doc.insertString(lastLineStart, messageText, null);
    lastText = messageText;
    repeatCount = 1;
  }

  private void repeatLastLine() throws BadLocationException {
    repeatCount++;
    StyledDocument doc = getStyledDocument();
    doc.remove(lastLineStart, doc.getLength() - lastLineStart);
    doc.insertString(
        lastLineStart,
        MessageFormat.format(
            GuiStrings.STRINGS.getString("messages.repeated"), lastText, repeatCount),
        null);
  }
}
