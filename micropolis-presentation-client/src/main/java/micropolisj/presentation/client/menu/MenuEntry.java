package micropolisj.presentation.client.menu;

/** One entry of a menu: a command, a submenu or a separator. */
public sealed interface MenuEntry permits MenuCommand, MenuGroup, MenuSeparator {}
