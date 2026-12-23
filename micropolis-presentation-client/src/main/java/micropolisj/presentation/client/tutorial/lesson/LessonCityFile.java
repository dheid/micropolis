// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.checkpoint.CheckpointCodec;
import micropolisj.gameplay.setting.GameMode;

/**
 * A city of a lesson that ships with the game: a playtest script of the same name builds it, and it
 * is shipped as a checkpoint of the moment its problems show, with the overlays and the evaluation,
 * so that starting a lesson simulates nothing ({@code docs/TUTORIAL.md}).
 */
@RequiredArgsConstructor
final class LessonCityFile {
  private final String name;

  /** Turns {@code empty} into the city, in the modern mode with all its rules. */
  void load(City empty) {
    String file = "/tutorial/" + name + ".checkpoint";
    try (InputStream city = LessonCityFile.class.getResourceAsStream(file)) {
      empty
          .getStorage()
          .getCheckpoints()
          .restore(
              CheckpointCodec.read(
                  new DataInputStream(checkNotNull(city, "no lesson city %s", file))));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the lesson city " + file, e);
    }
    // after restoring, so that rules added since the file was written are on too
    empty.getSettings().setMode(GameMode.MODERN);
  }
}
