// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.budget;

import java.util.List;

/** One column of the {@link BalanceTable}: a header above formatted cells, one per row. */
public record BalanceColumn(String header, List<String> cells) {

  public BalanceColumn {
    cells = List.copyOf(cells);
  }
}
