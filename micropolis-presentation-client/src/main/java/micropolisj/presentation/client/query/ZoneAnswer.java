package micropolisj.presentation.client.query;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.view.TrafficCourse;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;

/**
 * What the query tool found at a place: the building as the title, its levels and, where something
 * is wrong, the causes with what to do about them, and what is good about it.
 *
 * @param x the column of the place that was queried
 * @param y its row
 * @param title the building at the place, or a general title where there is none
 * @param levels density, land value, crime, pollution and growth, in this order, then the visits
 *     and the traffic where the modern mode rates them
 * @param explanations the causes of what is wrong at the place, the most important first; empty
 *     where nothing is wrong or the player switched the explanations off
 * @param strengths what is good about the place for its zone; empty where nothing is or the player
 *     switched the explanations off
 * @param note what the query did besides showing the card, such as opening the evaluation; empty
 *     where it did nothing else
 * @param route the tiles the trips of a zone drive now, from the road beside the zone to the one
 *     beside the destination; empty where the zone has none
 */
public record ZoneAnswer(
    int x,
    int y,
    String title,
    List<ZoneLevel> levels,
    List<ZoneExplanation> explanations,
    List<String> strengths,
    List<CityLocation> route,
    String note) {
  private static final ResourceBundle STATUS_STRINGS =
      new LocalizedBundle("strings.StatusMessages");

  /** The building number of a place without a building. */
  private static final int NO_BUILDING = -1;

  public ZoneAnswer {
    levels = List.copyOf(levels);
    explanations = List.copyOf(explanations);
    strengths = List.copyOf(strengths);
    route = List.copyOf(route);
  }

  /** The answer for {@code zone} at {@code x}, {@code y}, explained as the options ask. */
  public static ZoneAnswer forZone(int x, int y, ZoneStatus zone, GameOptions options) {
    String title =
        zone.getBuilding() == NO_BUILDING
            ? GuiStrings.STRINGS.getString("notification.query_hdr")
            : STATUS_STRINGS.getString("zone." + zone.getBuilding());
    return new ZoneAnswer(
        x,
        y,
        title,
        levelsOf(zone),
        options.explanations() ? explanationsOf(zone) : List.of(),
        options.explanations() ? strengthsOf(zone) : List.of(),
        zone.getRoute(),
        "");
  }

  private static List<ZoneLevel> levelsOf(ZoneStatus zone) {
    List<ZoneLevel> levels =
        new ArrayList<>(
            List.of(
                good("query.density", zone.getPopDensity()),
                good("query.value", zone.getLandValue()),
                bad("query.crime", zone.getCrimeLevel()),
                bad("query.pollution", zone.getPollution()),
                good("query.growth", zone.getGrowthRate())));
    if (zone.getVisits() > 0) {
      levels.add(visits(zone.getVisits()));
    }
    if (zone.getTraffic() > 0) {
      levels.add(traffic(zone.getTraffic(), zone.getTrafficCourse()));
    }
    return levels;
  }

  /** This answer with the note that the query opened the evaluation. */
  public ZoneAnswer withEvaluationOpened() {
    return new ZoneAnswer(
        x, y, title, levels, explanations, strengths, route, label("query.evaluation_opened"));
  }

  /**
   * The answer as one text for a screen reader, which cannot see the card: the building, each level
   * the causes with what to do about them and what is good about the place.
   */
  public String spoken() {
    String spokenLevels =
        levels.stream()
            .map(level -> level.label() + ": " + level.value())
            .collect(Collectors.joining(", "));
    String spokenCauses =
        explanations.stream()
            .map(explanation -> explanation.cause() + " " + explanation.action())
            .collect(Collectors.joining(" "));
    String withLevels = title + ". " + spokenLevels + spokenRoute();
    String remarks =
        Stream.concat(Stream.of(spokenCauses), strengths.stream())
            .filter(remark -> !remark.isEmpty())
            .collect(Collectors.joining(" "));
    String spoken = remarks.isEmpty() ? withLevels : withLevels + ". " + remarks;
    return note.isEmpty() ? spoken : spoken + " " + note;
  }

  private String spokenRoute() {
    return route.isEmpty() ? "" : ". " + MessageFormat.format(label("query.route"), routeLength());
  }

  /** The number of tiles of the route. */
  public int routeLength() {
    return route.size();
  }

  private static List<ZoneExplanation> explanationsOf(ZoneStatus zone) {
    return zone.getCauses().stream()
        .map(cause ->
            new ZoneExplanation(
                label("query.cause." + cause.name()), label("query.action." + cause.name())))
        .toList();
  }

  private static List<String> strengthsOf(ZoneStatus zone) {
    return zone.getStrengths().stream()
        .map(strength -> label("query.strength." + strength.name()))
        .toList();
  }

  /** A measure whose higher levels are welcome, as density and growth are. */
  private static ZoneLevel good(String labelKey, int status) {
    return new ZoneLevel(
        label(labelKey), words(status), step(status), /* worseWhenHigher= */ false);
  }

  /** A measure whose higher levels are bad news, as crime and pollution are. */
  private static ZoneLevel bad(String labelKey, int status) {
    return new ZoneLevel(label(labelKey), words(status), step(status), /* worseWhenHigher= */ true);
  }

  /** The visits are numbered from 1, apart from the levels of the classic query. */
  private static ZoneLevel visits(int level) {
    return new ZoneLevel(
        label("query.visits"), label("query.visits." + level), level, /* worseWhenHigher= */ false);
  }

  /**
   * The traffic is numbered from 1 like the visits, and the busier a road is, the worse. Its words
   * tell the course where the traffic rises or eases, as a pattern so that a language can order
   * them.
   */
  private static ZoneLevel traffic(int level, TrafficCourse course) {
    String words = label("query.traffic." + level);
    if (course != TrafficCourse.STEADY) {
      words = MessageFormat.format(label("query.traffic." + course.name()), words);
    }
    return new ZoneLevel(label("query.traffic"), words, level, /* worseWhenHigher= */ true);
  }

  private static String label(String key) {
    return GuiStrings.STRINGS.getString(key);
  }

  private static String words(int status) {
    return STATUS_STRINGS.getString("status." + status);
  }

  // the levels of all measures are numbered on, four for each: 1-4 density, 5-8 value and so on
  private static int step(int status) {
    return (status - 1) % ZoneLevel.STEPS + 1;
  }
}
