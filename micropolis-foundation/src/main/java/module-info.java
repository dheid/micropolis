// The foundation below the simulation and the subsystems of the front end: tile data, geometry and
// the read and event contracts they share. It requires no other module of the game.
module micropolis.foundation {
  requires com.google.common;
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.foundation.audio;
  exports micropolisj.foundation.map;
  exports micropolisj.foundation.power;
  exports micropolisj.foundation.setting;
  exports micropolisj.foundation.timing;
  exports micropolisj.foundation.view;
}
