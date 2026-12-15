// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.notification;

/** The sort of a notice, which a front end shows in a color of its own. */
public enum NoticeKind {
  /** Something went wrong in the city. */
  ALERT,
  /** Something to celebrate. */
  MILESTONE,
  /** The answer to a query of the player. */
  QUERY
}
