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

/** The number of how each problem changed since last year, in the modern mode (#1295). */
class EvaluationProblemChangeTest {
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
  void writesFewerVotesWithAMinusSign() {
    assertThat(fixture.change(-9).text()).isEqualTo("-9");
  }

  @Test
  void writesMoreVotesWithAPlusSign() {
    assertThat(fixture.change(5).text()).isEqualTo("+5");
  }

  @Test
  void writesNoChangeAsPlusMinusZero() {
    assertThat(fixture.change(0).text()).isEqualTo("±0");
  }

  @Test
  void writesTheMinusSignOfTheLanguage() {
    Locale.setDefault(Locale.forLanguageTag("sv"));

    assertThat(fixture.change(-9).text()).isEqualTo("−9");
  }

  @Test
  void showsNoChangeWithoutAYearBefore() {
    assertThat(fixture.change(() -> true)).isEqualTo(ProblemChange.UNKNOWN);
  }

  @Test
  void showsNoChangeInTheClassicMode() {
    fixture.remember(-9);

    assertThat(fixture.change(() -> false)).isEqualTo(ProblemChange.UNKNOWN);
  }
}
