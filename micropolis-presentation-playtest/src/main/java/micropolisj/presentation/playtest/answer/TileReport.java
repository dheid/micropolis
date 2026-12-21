package micropolisj.presentation.playtest.answer;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import micropolisj.gameplay.view.ZoneCause;
import org.jspecify.annotations.Nullable;

/**
 * The answer of the query tool, in words.
 *
 * @param causes the main causes of what is wrong at the tile, the most important first; left out
 *     where nothing is wrong
 * @param traffic how busy a road is: NONE, LIGHT, HEAVY or JAMMED; left out where the mode or the
 *     tile does not rate it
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
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String traffic) {

  public TileReport {
    causes = List.copyOf(causes);
  }
}
