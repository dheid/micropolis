// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.budget;

import java.util.List;

/** One year of the {@link BalanceTable}: a header above one amount per row. */
public record BalanceColumn(String header, List<BalanceAmount> cells) {

  public BalanceColumn {
    cells = List.copyOf(cells);
  }
}
