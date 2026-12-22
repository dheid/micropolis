package micropolisj.presentation.playtest.answer;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import micropolisj.gameplay.view.TrafficCourse;
import micropolisj.gameplay.view.ZoneCause;
import micropolisj.gameplay.view.ZoneStrength;
import org.jspecify.annotations.Nullable;

/**
 * The answer of the query tool, in words.
 *
 * @param causes the main causes of what is wrong at the tile, the most important first; left out
 *     where nothing is wrong
 * @param strengths what is good about the place for its zone; left out where nothing is
 * @param traffic how busy a road is: NONE, LIGHT, HEAVY or JAMMED; left out where the mode or the
 *     tile does not rate it
 * @param trafficCourse whether that traffic is RISING, STEADY or EASING; left out with it
 * @param routeLength the number of tiles the trips of a zone drive now; left out where the zone has
 *     no route
 */
public record TileReport(
    int x,
    int y,
    String building,
    String density,
    String landValue,
    String crime,
    String pollution,
    String growth,
    boolean powered,
    @JsonInclude(JsonInclude.Include.NON_EMPTY) List<ZoneCause> causes,
    @JsonInclude(JsonInclude.Include.NON_EMPTY) List<ZoneStrength> strengths,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String traffic,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable TrafficCourse trafficCourse,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer routeLength) {

  public TileReport {
    causes = List.copyOf(causes);
    strengths = List.copyOf(strengths);
  }
}
