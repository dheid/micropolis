// The headless playtest session: an adapter that drives the simulation with JSON commands. Jackson,
// Commons Lang and picocli serve only this adapter, so the simulation does not need them.
import micropolisj.presentation.playtest.picture.CityPainter;
import micropolisj.presentation.playtest.picture.FilmStudio;

module micropolis.presentation.playtest {
  requires com.google.common;
  requires com.fasterxml.jackson.annotation;
  requires info.picocli;
  requires micropolis.gameplay;
  requires micropolis.presentation.client;
  requires org.apache.commons.lang3;
  requires static lombok;
  requires static org.jspecify;
  requires tools.jackson.databind;

  // the painter of the front end implements the service of the playtest
  exports micropolisj.presentation.playtest.picture;

  uses CityPainter;
  uses FilmStudio;

  opens micropolisj.presentation.playtest to
      info.picocli,
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.answer to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.answer.budget to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.answer.loan to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.answer.rule to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.check to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.command to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.command.loan to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.command.rule to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.gamescenario to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.forecast to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.scenario to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.report to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.sweep to
      tools.jackson.databind;
  opens micropolisj.presentation.playtest.verify to
      info.picocli,
      tools.jackson.databind;
}
