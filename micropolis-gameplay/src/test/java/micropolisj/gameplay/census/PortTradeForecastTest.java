package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PortTradeForecastTest {

  private static final double TOLERANCE = 1e-9;

  private final Census census = new Census();

  @BeforeEach
  void fillCensus() {
    census.add(CensusCounter.RESIDENTIAL_POPULATION, 800);
    census.add(CensusCounter.COMMERCIAL_POPULATION, 100);
    census.add(CensusCounter.INDUSTRIAL_POPULATION, 100);
  }

  private DemandForecast forecast(PortTrade trade) {
    return DemandForecast.forecast(census, new History(), 0, trade);
  }

  @Test
  void twoSeaportsRaiseTheIndustrialRatioByTenPercent() {
    double without = forecast(PortTrade.NONE).industrial();

    assertThat(forecast(new PortTrade(2, 0)).industrial())
        .isCloseTo(without * 1.1, within(TOLERANCE));
  }

  @Test
  void sixSeaportsCountAsFourAndRaiseTheIndustrialRatioByTwentyPercent() {
    double without = forecast(PortTrade.NONE).industrial();

    assertThat(forecast(new PortTrade(6, 0)).industrial())
        .isCloseTo(without * 1.2, within(TOLERANCE));
  }

  @Test
  void twoAirportsRaiseTheCommercialRatioByTenPercent() {
    double without = forecast(PortTrade.NONE).commercial();

    assertThat(forecast(new PortTrade(0, 2)).commercial())
        .isCloseTo(without * 1.1, within(TOLERANCE));
  }

  @Test
  void sixAirportsCountAsFourAndRaiseTheCommercialRatioByTwentyPercent() {
    double without = forecast(PortTrade.NONE).commercial();

    assertThat(forecast(new PortTrade(0, 6)).commercial())
        .isCloseTo(without * 1.2, within(TOLERANCE));
  }

  @Test
  void seaportsDoNotChangeTheCommercialRatio() {
    assertThat(forecast(new PortTrade(3, 0)).commercial())
        .isEqualTo(forecast(PortTrade.NONE).commercial());
  }
}
