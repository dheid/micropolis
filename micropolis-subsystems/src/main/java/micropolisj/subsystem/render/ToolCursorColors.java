// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.subsystem.render;

import java.awt.Color;

/**
 * The colors of a tool cursor: the frame around its tiles and the translucent fill inside it.
 *
 * @param border the color of the frame
 * @param fill the color of the tiles, which may be translucent
 */
public record ToolCursorColors(Color border, Color fill) {}
