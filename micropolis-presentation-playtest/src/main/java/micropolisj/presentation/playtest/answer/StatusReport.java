package micropolisj.presentation.playtest.answer;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.playtest.gamescenario.ScenarioStatus;
import org.jspecify.annotations.Nullable;

/** The whole state of the city. */
public record StatusReport(
    String date,
    int week,
    Difficulty difficulty,
    int funds,
    int population,
    ByZone demand,
    BrakesByZone demandBrakes,
    int taxPercent,
    int score,
    List<String> problems,
    int unpowered,
    int powerUse,
    int powerCapacity,
    boolean autoBudget,
    boolean autoBulldoze,
    boolean disasters,
    GameMode mode,
    String mapDigest,
    @Nullable ScenarioStatus scenario,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable RunReport run) {
  // Copies the collections, so that an answer does not change after it was made.
  public StatusReport {
    problems = List.copyOf(problems);
  }
}
