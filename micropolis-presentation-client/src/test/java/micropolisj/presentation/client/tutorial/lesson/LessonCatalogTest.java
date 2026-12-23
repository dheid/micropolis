// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LessonCatalogTest {
  @Test
  void findsALessonByItsName() {
    assertThat(LessonCatalog.named(SmogLesson.KEY)).isSameAs(SmogLesson.PREPARED);
  }
}
