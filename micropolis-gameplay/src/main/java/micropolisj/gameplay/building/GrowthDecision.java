// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import java.util.random.RandomGenerator;

/** Whether a zone grows, shrinks or stays as it is in one step. */
enum GrowthDecision {
  GROW,
  SHRINK,
  STAY;

  /** Scores at or below the negated limit never grow, scores at or above it never shrink. */
  private static final int SCORE_LIMIT = 350;

  /** Distance from zero that a random number must overcome, about 40% of its range. */
  private static final int THRESHOLD = 26_380;

  /** The original draws signed 16 bit numbers. */
  private static final int RANDOM_RANGE = 0x10000;

  /**
   * Draws at most one number for growth and then at most one for shrinking, and none for what the
   * score rules out, so that the sequence of random numbers is that of the original.
   */
  static GrowthDecision decide(int score, boolean mayGrow, RandomGenerator random) {
    if (mayGrow && score > -SCORE_LIMIT && score - THRESHOLD > draw(random)) {
      return GROW;
    }
    if (score < SCORE_LIMIT && score + THRESHOLD < draw(random)) {
      return SHRINK;
    }
    return STAY;
  }

  private static int draw(RandomGenerator random) {
    return random.nextInt(RANDOM_RANGE) - RANDOM_RANGE / 2;
  }
}
