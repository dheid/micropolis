// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.evaluation;

import java.text.MessageFormat;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedNumbers;

/**
 * How the votes for one problem changed since last year: in percentage points, as a signed number
 * and as words for screen readers. Both texts are empty while the change is unknown or not shown.
 */
public record ProblemChange(int points, String text, String spoken) {
  /** No change to show. */
  public static final ProblemChange UNKNOWN = new ProblemChange(0, "", "");

  /** A change of {@code points}, written for the language of the game. */
  static ProblemChange forPoints(int points) {
    String number = LocalizedNumbers.number(points);
    if (points == 0) {
      return new ProblemChange(points, "±" + number, phrase("same"));
    }
    return points > 0
        ? new ProblemChange(points, "+" + number, spoken("more", points))
        : new ProblemChange(points, number, spoken("fewer", -points));
  }

  private static String spoken(String direction, int points) {
    return new MessageFormat(phrase(direction), LocalizedNumbers.gameLocale())
        .format(new Object[] {points});
  }

  private static String phrase(String direction) {
    return GuiStrings.STRINGS.getString("evaluation.problem_change." + direction);
  }
}
