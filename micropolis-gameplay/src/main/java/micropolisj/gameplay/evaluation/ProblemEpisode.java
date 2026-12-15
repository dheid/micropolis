package micropolisj.gameplay.evaluation;

/**
 * The time a problem has been on the list.
 *
 * @param years how often it was on it
 * @param yearsGone for how many years it has been off it
 * @param worst how bad it was at its worst
 * @param before the services of the city when the problem appeared
 */
record ProblemEpisode(int years, int yearsGone, int worst, CityServices before) {

  ProblemEpisode seenAgain(int severity) {
    return new ProblemEpisode(years + 1, 0, Math.max(worst, severity), before);
  }

  ProblemEpisode missed() {
    return new ProblemEpisode(years, yearsGone + 1, worst, before);
  }
}
