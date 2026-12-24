package micropolisj.presentation.client.forecast;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.query.ZoneMeasure;

/** A row of the forecast card. */
@Getter
@RequiredArgsConstructor
public enum ForecastMeasure {
  LAND_VALUE("menu.overlays.LANDVALUE_OVERLAY", /* worseWhenHigher= */ false),
  CRIME(ZoneMeasure.CRIME.labelKey(), /* worseWhenHigher= */ true),
  POLLUTION(ZoneMeasure.POLLUTION.labelKey(), /* worseWhenHigher= */ true),
  POPULATION("preview.population", /* worseWhenHigher= */ false),
  FUNDS("preview.funds", /* worseWhenHigher= */ false),
  UNPOWERED_ZONES("preview.unpowered", /* worseWhenHigher= */ true);

  /** The key of the name of the row in the texts of the game. */
  private final String labelKey;

  private final boolean worseWhenHigher;
}
