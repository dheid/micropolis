// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.layout;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** A part of fixed size, as the tools. */
class FoldingPartFixedSizeTest {
  private static final int PREFERRED = 200;
  private static final int AVAILABLE = 1000;

  private final FoldingPart fixed = FoldingPart.fixedSize();

  @Test
  void isNotResizable() {
    assertThat(fixed.isResizable()).isFalse();
  }

  @Test
  void keepsItsSizeWhenDraggedLessThanHalfway() {
    fixed.dragTo(150, PREFERRED);

    assertThat(fixed.shownLength(PREFERRED, AVAILABLE)).isEqualTo(PREFERRED);
  }

  @Test
  void foldsWhenDraggedMoreThanHalfway() {
    fixed.dragTo(90, PREFERRED);

    assertThat(fixed.isFolded()).isTrue();
  }

  @Test
  void keepsItsSizeWhenDraggedLonger() {
    fixed.dragTo(400, PREFERRED);

    assertThat(fixed.shownLength(PREFERRED, AVAILABLE)).isEqualTo(PREFERRED);
  }
}
