// The city simulation. It needs no desktop module, so it runs without a display. Jackson, Commons
// Lang and picocli serve the headless playtest session.
import micropolisj.playtest.picture.CityPainter;

module micropolis.engine {
  requires com.google.common;
  requires com.fasterxml.jackson.annotation;
  requires info.picocli;
  requires java.logging;
  requires org.apache.commons.lang3;
  requires static lombok;
  requires static org.jspecify;
  requires tools.jackson.databind;

  exports micropolisj.engine;
  exports micropolisj.engine.build;
  exports micropolisj.engine.economy;
  exports micropolisj.engine.evaluation;
  exports micropolisj.engine.event;
  exports micropolisj.engine.generation;
  exports micropolisj.engine.map;
  exports micropolisj.engine.persistence;
  exports micropolisj.engine.scenario;
  exports micropolisj.engine.setting;
  exports micropolisj.engine.simulation;
  exports micropolisj.engine.statistics;
  exports micropolisj.engine.tool;
  exports micropolisj.engine.view;
  // the painter of the front end implements the service of the playtest
  exports micropolisj.playtest.picture;

  uses CityPainter;

  opens micropolisj.playtest to
      info.picocli,
      tools.jackson.databind;
  opens micropolisj.playtest.answer to
      tools.jackson.databind;
  opens micropolisj.playtest.check to
      tools.jackson.databind;
  opens micropolisj.playtest.command to
      tools.jackson.databind;
  opens micropolisj.playtest.report to
      tools.jackson.databind;
}
