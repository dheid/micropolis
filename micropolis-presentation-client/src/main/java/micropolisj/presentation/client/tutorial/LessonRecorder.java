// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import java.util.Set;
import java.util.function.Consumer;
import micropolisj.presentation.client.setting.LessonList;

/** Remembers how the lessons ended. */
public final class LessonRecorder {
  private LessonRecorder() {}

  /**
   * Keeps a finished lesson and takes one that the player ended as declined. {@code finished} gets
   * the finished lessons at once and after each further one.
   */
  public static void follow(Tutorial tutorial, LessonList lessons, Consumer<Set<String>> finished) {
    finished.accept(lessons.getFinished());
    tutorial.subscribe(() ->
        tutorial
            .getEnd()
            .ifPresent(end -> {
              if (end.reason() == EndReason.FINISHED) {
                lessons.rememberFinished(end.lesson().key());
                finished.accept(lessons.getFinished());
              } else if (end.reason() == EndReason.STOPPED) {
                lessons.rememberDeclined(end.lesson().key());
              }
            }));
  }
}
