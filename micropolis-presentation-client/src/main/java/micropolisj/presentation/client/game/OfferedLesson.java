// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.game;

/**
 * The lesson of the tutorial that the "new city" window offers.
 *
 * @param key names the lesson, to remember that the player declined it
 * @param start starts it
 */
public record OfferedLesson(String key, Runnable start) {}
