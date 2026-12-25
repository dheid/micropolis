// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.notification;

import micropolisj.foundation.map.CityLocation;
import org.jspecify.annotations.Nullable;

/**
 * What the notification pane shows.
 *
 * @param title the heading
 * @param lead the line that stands out above the detail, such as how many zones are dark, or empty
 * @param detail the text below it, as plain text
 * @param cause why it happened and what the player can do, or empty
 * @param kind the sort of the notice
 * @param location the place to show on the map, or null for a notice without a place
 * @param link the address the notice offers to open, empty for a notice without one
 */
public record Notice(
    String title,
    String lead,
    String detail,
    String cause,
    NoticeKind kind,
    @Nullable CityLocation location,
    String link) {
  // keeps a copy of the place, because a location can be moved
  public Notice {
    location = copyOf(location);
  }

  /** This notice with the words of {@code next} below its own. */
  Notice followedBy(Notice next) {
    String heading = next.lead.isEmpty() ? next.title : next.title + " – " + next.lead;
    String both = detail + "\n\n" + heading + "\n" + next.detail;
    return new Notice(title, lead, both, cause, kind, location, link);
  }

  @Override
  public @Nullable CityLocation location() {
    return copyOf(location);
  }

  private static @Nullable CityLocation copyOf(@Nullable CityLocation place) {
    return place == null ? null : new CityLocation(place.getX(), place.getY());
  }
}
