// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import java.util.List;
import micropolisj.presentation.client.tutorial.PreparedLesson;

/** The lessons there are, in the order they are offered. */
public final class LessonCatalog {
  public static final List<PreparedLesson> ALL =
      List.of(
          new PreparedLesson(
              GettingStartedLesson.LESSON,
              GettingStartedCity::found,
              GettingStartedCity::startPlace),
          MoneyLesson.PREPARED,
          SafetyLesson.PREPARED,
          SmogLesson.PREPARED);

  private LessonCatalog() {}

  /** The lesson with that key. */
  public static PreparedLesson named(String key) {
    return ALL.stream()
        .filter(prepared -> prepared.lesson().key().equals(key))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("No lesson " + key));
  }
}
