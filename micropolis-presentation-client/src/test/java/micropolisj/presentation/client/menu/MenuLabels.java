// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.menu;

/** What a menu entry reads. */
final class MenuLabels {
  private MenuLabels() {}

  static String label(MenuEntry entry) {
    return switch (entry) {
      case MenuCommand command -> command.label();
      case MenuGroup group -> group.label();
      default -> "-";
    };
  }
}
