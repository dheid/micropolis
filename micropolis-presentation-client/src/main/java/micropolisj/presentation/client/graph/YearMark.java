// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.graph;

/**
 * A labeled year on the time axis.
 *
 * @param step the place on the axis, 0 to 119
 * @param year the year to write
 * @param row 0 for the upper row of labels, 1 for the lower one, so that neighbors do not overlap
 */
public record YearMark(int step, int year, int row) {}
