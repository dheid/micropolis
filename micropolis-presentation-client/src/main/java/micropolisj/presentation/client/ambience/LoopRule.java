package micropolisj.presentation.client.ambience;

import java.util.Set;

/**
 * How loud a loop is by the tiles it belongs to. The level grows with the square root of their part
 * of the view, because twice as many sources have twice the power, and no further once the part is
 * {@code full}: more of them are fuller, not louder.
 *
 * @param full the part of the view, from 0 to 1, from which on the loop is at its loudest
 * @param byDay the loudest level by day
 * @param byNight the loudest level while the map shows the night
 */
record LoopRule(String loop, Set<TileGroup> groups, float full, float byDay, float byNight) {
  double levelIn(AmbienceMoment moment) {
    double heard = Math.sqrt(Math.min(1, moment.survey().share(groups) / full));
    return heard * (moment.dark() ? byNight : byDay) * moment.zoom().getDistricts();
  }
}
