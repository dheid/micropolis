// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.evaluation;

/**
 * One problem the citizens voted for: its name, the share of the votes as text, the share in
 * percent as {@code votes} and its change since last year.
 */
public record ProblemRow(String name, String votesText, int votes, ProblemChange change) {}
