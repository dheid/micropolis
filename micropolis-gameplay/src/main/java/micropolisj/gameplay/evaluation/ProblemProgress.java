package micropolisj.gameplay.evaluation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;

/**
 * Notices when a top problem of the city is solved. A problem must be on the list for two years in
 * a row and then stay off it for two, so that one hovering around the edge is not praised every
 * year.
 */
final class ProblemProgress implements Checkpointed {
  private static final int YEARS_TO_COUNT = 2;
  private static final ProblemEpisode NO_EPISODE =
      new ProblemEpisode(0, 0, 0, new CityServices(0, 0, 0, 0, 0, 0, 0, 0));

  /** The praise where it is not visible what helped. */
  private static final Map<CityProblem, MicropolisMessage> PLAIN =
      Map.of(
          CityProblem.CRIME, MicropolisMessage.CRIME_SOLVED,
          CityProblem.POLLUTION, MicropolisMessage.POLLUTION_SOLVED,
          CityProblem.HOUSING, MicropolisMessage.HOUSING_SOLVED,
          CityProblem.TAXES, MicropolisMessage.TAXES_SOLVED,
          CityProblem.TRAFFIC, MicropolisMessage.TRAFFIC_SOLVED,
          CityProblem.UNEMPLOYMENT, MicropolisMessage.UNEMPLOYMENT_SOLVED,
          CityProblem.FIRE, MicropolisMessage.FIRE_SOLVED);

  /** The praise that names what the player did, for the problems that have such a cause. */
  private static final Map<CityProblem, MicropolisMessage> HELPED =
      Map.of(
          CityProblem.CRIME, MicropolisMessage.CRIME_SOLVED_BY_POLICE,
          CityProblem.TRAFFIC, MicropolisMessage.TRAFFIC_SOLVED_BY_RAIL,
          CityProblem.TAXES, MicropolisMessage.TAXES_SOLVED_BY_TAX_CUT,
          CityProblem.UNEMPLOYMENT, MicropolisMessage.UNEMPLOYMENT_SOLVED_BY_JOBS,
          CityProblem.HOUSING, MicropolisMessage.HOUSING_SOLVED_BY_HOMES,
          CityProblem.FIRE, MicropolisMessage.FIRE_SOLVED_BY_FIRE_DEPARTMENT);

  private final Map<CityProblem, ProblemEpisode> episodes = new EnumMap<>(CityProblem.class);

  void forget() {
    episodes.clear();
  }

  /** Takes in the judgement of a year and returns the praise it earns. */
  List<MicropolisMessage> judge(
      Collection<CityProblem> top, Map<CityProblem, Integer> severities, CityServices services) {
    List<MicropolisMessage> praise = new ArrayList<>();
    for (CityProblem problem : CityProblem.values()) {
      int severity = severities.getOrDefault(problem, 0);
      if (top.contains(problem)) {
        seen(problem, severity, services);
      } else {
        missed(problem, severity, services).ifPresent(praise::add);
      }
    }
    return praise;
  }

  private void seen(CityProblem problem, int severity, CityServices services) {
    episodes.compute(
        problem,
        (key, episode) ->
            episode == null
                ? new ProblemEpisode(1, 0, severity, services)
                : episode.seenAgain(severity));
  }

  private Optional<MicropolisMessage> missed(
      CityProblem problem, int severity, CityServices services) {
    ProblemEpisode episode = episodes.get(problem);
    if (episode == null) {
      return Optional.empty();
    }
    if (episode.years() < YEARS_TO_COUNT) {
      episodes.remove(problem);
      return Optional.empty();
    }
    ProblemEpisode missed = episode.missed();
    episodes.put(problem, missed);
    // a problem that only got outranked has not become any better
    if (missed.yearsGone() < YEARS_TO_COUNT || severity >= missed.worst()) {
      return Optional.empty();
    }
    episodes.remove(problem);
    Map<CityProblem, MicropolisMessage> praise =
        services.grewAgainst(problem, missed.before()) ? HELPED : PLAIN;
    return Optional.ofNullable(praise.get(problem));
  }

  @Override
  public void sync(StateCursor state) {
    for (CityProblem problem : CityProblem.values()) {
      ProblemEpisode episode = episodes.get(problem);
      if (state.sync(episode != null)) {
        episodes.put(problem, synced(episode != null ? episode : NO_EPISODE, state));
      } else {
        episodes.remove(problem);
      }
    }
  }

  private static ProblemEpisode synced(ProblemEpisode episode, StateCursor state) {
    int years = state.sync(episode.years());
    int yearsGone = state.sync(episode.yearsGone());
    int worst = state.sync(episode.worst());
    CityServices before = episode.before();
    int policeStations = state.sync(before.policeStations());
    int policeEffect = state.sync(before.policeEffect());
    int fireStations = state.sync(before.fireStations());
    int fireEffect = state.sync(before.fireEffect());
    int rails = state.sync(before.rails());
    int[] growth = {before.taxRate(), before.workplaces(), before.residentialZones()};
    state.since(
        StateLayout.PROBLEM_GROWTH,
        cursor -> cursor.syncAll(growth),
        () -> {
          // nothing is known to have grown, so that no episode earns credit it cannot prove
          growth[0] = 0;
          growth[1] = Integer.MAX_VALUE;
          growth[2] = Integer.MAX_VALUE;
        });
    return new ProblemEpisode(
        years,
        yearsGone,
        worst,
        new CityServices(
            policeStations,
            policeEffect,
            fireStations,
            fireEffect,
            rails,
            growth[0],
            growth[1],
            growth[2]));
  }
}
