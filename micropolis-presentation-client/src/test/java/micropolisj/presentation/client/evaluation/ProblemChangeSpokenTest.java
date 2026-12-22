// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What screen readers say about the change of a problem (#1295). */
class ProblemChangeSpokenTest {
  private final ProblemChangeFixture fixture = new ProblemChangeFixture();
  private final Locale before = Locale.getDefault();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @AfterEach
  void restore() {
    Locale.setDefault(before);
  }

  @Test
  void saysHowManyPointsFewer() {
    assertThat(fixture.change(-9).spoken()).isEqualTo("9 points fewer than last year.");
  }

  @Test
  void saysASinglePointMore() {
    assertThat(fixture.change(1).spoken()).isEqualTo("1 point more than last year.");
  }

  @Test
  void saysThatNothingChanged() {
    assertThat(fixture.change(0).spoken()).isEqualTo("The same as last year.");
  }

  @Test
  void speaksTheLanguageOfTheGame() {
    Locale.setDefault(Locale.FRENCH);

    assertThat(fixture.change(-2).spoken()).isEqualTo("2 points de moins que l'an dernier.");
  }
}
