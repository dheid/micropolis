package micropolisj.gameplay.persistence;

import java.util.List;
import java.util.Set;
import micropolisj.gameplay.economy.LoanBalance;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;

/** The values of a city whose every value is in range, for tests of loading and saving. */
final class ExampleCity {

  static final CityRecord VALUES =
      new CityRecord(
          120,
          40,
          60,
          300,
          -200,
          100,
          4800,
          30,
          20,
          140,
          25,
          35,
          1,
          2,
          640,
          12_345,
          /* autoBulldoze= */ true,
          /* autoBudget= */ false,
          /* autoGo= */ true,
          9,
          Speed.FAST,
          0.5,
          0.75,
          1.0,
          TaxYear.unbooked(9),
          /* scenario= */ null,
          /* chronicle= */ null,
          GameMode.CLASSIC,
          Set.of(),
          LoanBalance.NONE,
          /* goals= */ List.of(),
          /* run= */ null,
          ClassicHeader.NONE);

  /**
   * The values of a file without the section of the mode, which plays in the default mode with the
   * classic rules.
   */
  static final CityRecord LOADED_WITHOUT_MODE = VALUES.withMode(GameMode.DEFAULT);

  private ExampleCity() {}
}
