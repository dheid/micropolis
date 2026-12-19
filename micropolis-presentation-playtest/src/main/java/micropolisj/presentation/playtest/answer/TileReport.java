package micropolisj.presentation.playtest.answer;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import micropolisj.gameplay.view.ZoneCause;

/**
 * The answer of the query tool, in words.
 *
 * @param causes the main causes of what is wrong at the tile, the most important first; left out
 *     where nothing is wrong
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
    @JsonInclude(JsonInclude.Include.NON_EMPTY) List<ZoneCause> causes) {

  public TileReport {
    causes = List.copyOf(causes);
  }
}
