package micropolisj.presentation.playtest.answer;

import java.util.List;
import micropolisj.presentation.playtest.gamescenario.ScenarioStatus;
import org.jspecify.annotations.Nullable;

/** The facts of the short status that changed; unchanged ones are absent. */
record StatusChanges(
    @Nullable String date,
    @Nullable Integer funds,
    @Nullable Integer population,
    @Nullable ByZone demand,
    @Nullable BrakesByZone demandBrakes,
    @Nullable List<String> problems,
    @Nullable Integer unpowered,
    @Nullable ScenarioStatus scenario) {}
