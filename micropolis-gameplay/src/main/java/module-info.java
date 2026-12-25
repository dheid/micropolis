// The city simulation. It needs no desktop module, so it runs without a display.
module micropolis.gameplay {
  requires com.google.common;
  requires transitive micropolis.foundation;
  requires java.logging;
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.gameplay;
  exports micropolisj.gameplay.build;
  exports micropolisj.gameplay.checkpoint;
  exports micropolisj.gameplay.economy;
  exports micropolisj.gameplay.evaluation;
  exports micropolisj.gameplay.event;
  exports micropolisj.gameplay.generation;
  exports micropolisj.gameplay.goal;
  exports micropolisj.gameplay.move;
  exports micropolisj.gameplay.persistence;
  exports micropolisj.gameplay.replay;
  exports micropolisj.gameplay.run;
  exports micropolisj.gameplay.scenario;
  exports micropolisj.gameplay.setting;
  exports micropolisj.gameplay.simulation;
  exports micropolisj.gameplay.state;
  exports micropolisj.gameplay.statistics;
  exports micropolisj.gameplay.tool;
  exports micropolisj.gameplay.view;
}
