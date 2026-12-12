// The city simulation. It needs nothing but the Java base module, so it runs without a display.
module micropolis.engine {
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.engine;
  exports micropolisj.engine.economy;
  exports micropolisj.engine.evaluation;
  exports micropolisj.engine.event;
  exports micropolisj.engine.generation;
  exports micropolisj.engine.map;
  exports micropolisj.engine.persistence;
  exports micropolisj.engine.setting;
  exports micropolisj.engine.statistics;
  exports micropolisj.engine.tool;
}
