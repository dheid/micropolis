// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.foundation.map;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class TileSpecScanner {
  private static final char QUOTE = '"';

  private final String str;

  private int off;

  private void skipWhitespace() {
    while (off < str.length() && Character.isWhitespace(str.charAt(off))) {
      off++;
    }
  }

  int peekChar() {
    skipWhitespace();
    return off < str.length() ? str.charAt(off) : -1;
  }

  void eatChar(int ch) {
    skipWhitespace();
    assert str.charAt(off) == ch;
    off++;
  }

  String readAttributeKey() {
    skipWhitespace();

    int start = off;
    while (off < str.length()
        && (str.charAt(off) == '-' || Character.isLetterOrDigit(str.charAt(off)))) {
      off++;
    }

    return str.substring(start, off);
  }

  String readAttributeValue() {
    return readString();
  }

  String readImageSpec() {
    return readString();
  }

  private String readString() {
    skipWhitespace();

    int endQuote = 0; // any whitespace or certain punctuation
    if (peekChar() == QUOTE) {
      off++;
      endQuote = QUOTE;
    }

    int start = off;
    while (off < str.length()) {
      int c = str.charAt(off);
      if (c == endQuote) {
        int end = off;
        off++;
        return str.substring(start, end);
      } else if (endQuote == 0 && (Character.isWhitespace(c) || c == ')' || c == '|')) {
        int end = off;
        return str.substring(start, end);
      }
      off++;
    }
    return str.substring(start);
  }

  boolean hasMore() {
    return peekChar() != -1;
  }
}
