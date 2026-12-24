package micropolisj.presentation.client.audio;

import micropolisj.gameplay.evaluation.EvaluationView;

/**
 * What the crowd goes by.
 *
 * @param surveyed whether the citizens have been asked about the mayor, which nobody was in a city
 *     without inhabitants
 * @param approval how many of a hundred citizens approve of the mayor
 * @param sizeClass from 0, a village, upwards
 * @param week the city time, which counts weeks
 * @param taxRate the chosen tax rate in percent
 */
public record CityMood(boolean surveyed, int approval, int sizeClass, int week, int taxRate) {

  /** The mood of the city with that evaluation, city time and tax rate. */
  public static CityMood reading(EvaluationView evaluation, int week, int taxRate) {
    // without a survey there are neither votes for nor against the mayor
    int approval = evaluation.getCityYes();
    boolean surveyed = approval + evaluation.getCityNo() > 0;
    return new CityMood(surveyed, approval, evaluation.getCityClass(), week, taxRate);
  }
}
