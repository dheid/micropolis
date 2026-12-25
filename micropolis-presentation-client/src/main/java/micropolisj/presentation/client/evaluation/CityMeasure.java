package micropolisj.presentation.client.evaluation;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** What a player may choose to judge a city by. */
@RequiredArgsConstructor
public enum CityMeasure {
  POPULATION(/* higherBetter= */ true),
  CRIME(/* higherBetter= */ false),
  TRAFFIC(/* higherBetter= */ false),
  LAND_VALUE(/* higherBetter= */ true),
  POLLUTION(/* higherBetter= */ false),
  FUNDS(/* higherBetter= */ true);

  @Getter private final boolean higherBetter;
}
