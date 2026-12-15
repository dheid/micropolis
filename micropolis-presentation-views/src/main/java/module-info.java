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
  exports micropolisj.presentation.views.dialog;
  exports micropolisj.presentation.views.input;
  exports micropolisj.presentation.views.panel;
  exports micropolisj.presentation.views.prompt;
  exports micropolisj.presentation.views.setting;
}
