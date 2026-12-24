package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.timing.WindDirection;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.setting.Tuning;
import org.junit.jupiter.api.Test;

/** The wind of the status bar: which way it blows, and only while it has an effect. */
class StatusBarWindTest {
  private final StatusBarModel status = new StatusBarModel();
  private final AtomicInteger changes = new AtomicInteger();

  private static CityOptions options(GameMode mode, CityRule... rules) {
    return new CityOptions(
        /* autoBulldoze= */ true,
        /* autoBudget= */ false,
        /* autoGo= */ false,
        Speed.NORMAL,
        /* noDisasters= */ true,
        0,
        mode,
        Set.of(rules),
        Tuning.DEFAULT);
  }

  @Test
  void showsTheWindWhileItCarriesThePollution() {
    status.showWind(options(GameMode.MODERN, CityRule.WIND_DRIFTS_POLLUTION));

    assertThat(status.getWind()).contains(WindDirection.EAST);
  }

  @Test
  void showsTheWindWhileItSpreadsFire() {
    status.showWind(options(GameMode.MODERN, CityRule.WIND_SPREADS_FIRE));

    assertThat(status.getWind()).contains(WindDirection.EAST);
  }

  @Test
  void showsNoWindInTheClassicMode() {
    status.showWind(options(GameMode.CLASSIC, CityRule.WIND_DRIFTS_POLLUTION));

    assertThat(status.getWind()).isEmpty();
  }

  @Test
  void losesTheWindWhenBothRulesAreSwitchedOff() {
    status.showWind(options(GameMode.MODERN, CityRule.WIND_DRIFTS_POLLUTION));
    status.showWind(options(GameMode.MODERN));

    assertThat(status.getWind()).isEmpty();
  }

  @Test
  void turnsWithTheDate() {
    status.showWind(options(GameMode.MODERN, CityRule.WIND_DRIFTS_POLLUTION));
    status.showCensus(new FixedCityTime(12), 100);

    assertThat(status.getWind()).contains(WindDirection.NORTH);
  }

  @Test
  void tellsSubscribersOnceThatTheWindShows() {
    status.subscribe(changes::incrementAndGet);
    status.showWind(options(GameMode.MODERN, CityRule.WIND_SPREADS_FIRE));
    status.showWind(options(GameMode.MODERN, CityRule.WIND_DRIFTS_POLLUTION));

    assertThat(changes).hasValue(1);
  }
}
