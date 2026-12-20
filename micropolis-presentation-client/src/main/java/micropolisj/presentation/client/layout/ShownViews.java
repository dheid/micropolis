// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.layout;

import micropolisj.foundation.map.MapState;

/** The map of the small map and which parts of the window show. */
public record ShownViews(
    MapState map, boolean evaluation, boolean graphs, boolean tools, boolean sidePanel) {}
