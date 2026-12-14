// The city simulation. It needs no desktop module, so it runs without a display.
module micropolis.gameplay {
  requires com.google.common;
  requires transitive micropolis.foundation;
  requires java.logging;
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.engine;
  exports micropolisj.engine.build;
  exports micropolisj.engine.economy;
  exports micropolisj.engine.evaluation;
  exports micropolisj.engine.event;
  exports micropolisj.engine.generation;
  exports micropolisj.engine.persistence;
  exports micropolisj.engine.scenario;
  exports micropolisj.engine.setting;
  exports micropolisj.engine.simulation;
  exports micropolisj.engine.statistics;
  exports micropolisj.engine.tool;
  exports micropolisj.engine.view;
}
