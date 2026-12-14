// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.foundation.map;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/** The attributes and images that the recipe entry of a tile spells out. */
record TileSpecNotation(Map<String, String> attributes, List<String> images) {
  private static final char ATTRIBUTE_START = '(';
  private static final char ATTRIBUTE_END = ')';
  private static final char VALUE_START = '=';

  static TileSpecNotation read(String inStr, Properties tilesRc) {
    TileSpecNotation notation = new TileSpecNotation(new HashMap<>(), new ArrayList<>());
    notation.load(inStr, tilesRc);
    return notation;
  }

  private void load(String inStr, Properties tilesRc) {
    TileSpecScanner in = new TileSpecScanner(inStr);

    while (in.hasMore()) {
      if (in.peekChar() == ATTRIBUTE_START) {
        loadAttribute(in, tilesRc);
      } else if (in.peekChar() == '|' || in.peekChar() == ',') {
        in.eatChar(in.peekChar());
      } else {
        images.add(in.readImageSpec());
      }
    }
  }

  private void loadAttribute(TileSpecScanner in, Properties tilesRc) {
    in.eatChar(ATTRIBUTE_START);
    String key = in.readAttributeKey();
    String value = "true";
    if (in.peekChar() == VALUE_START) {
      in.eatChar(VALUE_START);
      value = in.readAttributeValue();
    }
    in.eatChar(ATTRIBUTE_END);

    // only the first occurrence of an attribute inherits the recipe entry of the same name
    if (attributes.put(key, value) == null) {
      String inherited = tilesRc.getProperty(key);
      if (inherited != null) {
        load(inherited, tilesRc);
      }
    }
  }
}
