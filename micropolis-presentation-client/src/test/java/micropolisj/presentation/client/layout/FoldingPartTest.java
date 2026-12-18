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

/** A resizable part. */
class FoldingPartTest {
  private static final int PREFERRED = 200;
  private static final int AVAILABLE = 1000;

  private final FoldingPart resizable = FoldingPart.resizable();

  @Test
  void showsThePreferredLengthAtFirst() {
    assertThat(resizable.shownLength(PREFERRED, AVAILABLE)).isEqualTo(PREFERRED);
  }

  @Test
  void neverTakesMoreThanIsAvailable() {
    assertThat(resizable.shownLength(PREFERRED, 150)).isEqualTo(150);
  }

  @Test
  void showsNothingWhenFolded() {
    FoldingPart part = FoldingPart.foldedAtFirst();

    assertThat(part.shownLength(PREFERRED, AVAILABLE)).isZero();
  }

  @Test
  void foldsOnToggle() {
    resizable.toggle();

    assertThat(resizable.isFolded()).isTrue();
  }

  @Test
  void unfoldsOnASecondToggle() {
    resizable.toggle();
    resizable.toggle();

    assertThat(resizable.shownLength(PREFERRED, AVAILABLE)).isEqualTo(PREFERRED);
  }

  @Test
  void keepsTheLengthItWasDraggedTo() {
    resizable.dragTo(300, PREFERRED);

    assertThat(resizable.shownLength(PREFERRED, AVAILABLE)).isEqualTo(300);
  }

  @Test
  void foldsWhenDraggedToNothing() {
    resizable.dragTo(0, PREFERRED);

    assertThat(resizable.isFolded()).isTrue();
  }

  @Test
  void returnsToTheDraggedLengthAfterFolding() {
    resizable.dragTo(300, PREFERRED);
    resizable.toggle();
    resizable.toggle();

    assertThat(resizable.shownLength(PREFERRED, AVAILABLE)).isEqualTo(300);
  }

  @Test
  void resizableWhenNotOfFixedSize() {
    assertThat(resizable.isResizable()).isTrue();
  }
}
