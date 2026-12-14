// The views of the Swing front end: panels, dialogs, prompts and settings, built on its
// subsystems. They know no window.
module micropolis.presentation.views {
  requires com.formdev.flatlaf;
  requires com.google.common;
  requires micropolis.gameplay;
  requires micropolis.presentation.client;
  requires micropolis.subsystems;
  requires java.desktop;
  requires java.prefs;
  requires static lombok;
  requires static org.jspecify;

  // the window wires them; the painter of the playtest draws with the panels and dialogs
  exports micropolisj.gui.dialog;
  exports micropolisj.gui.input;
  exports micropolisj.gui.panel;
  exports micropolisj.gui.prompt;
  exports micropolisj.gui.setting;
}
