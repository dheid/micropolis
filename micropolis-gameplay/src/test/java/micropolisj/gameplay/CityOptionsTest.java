package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.Set;
import micropolisj.gameplay.economy.LoanBalance;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.persistence.ClassicHeader;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.setting.Tuning;
import org.junit.jupiter.api.Test;

class CityOptionsTest {

  private final CityOptions options = CityOptions.initial();

  @Test
  void aNewCityBulldozesAutomaticallyAtNormalSpeed() {
    assertThat(options)
        .isEqualTo(
            new CityOptions(
                /* autoBulldoze= */ true,
                /* autoBudget= */ false,
                /* autoGo= */ false,
                Speed.NORMAL,
                /* noDisasters= */ true,
                0,
                GameMode.CLASSIC,
                Set.of(),
                Tuning.DEFAULT));
  }

  @Test
  void theClassicModeHasNoRuleWhateverTheSetHolds() {
    assertThat(
            options
                .withRules(Set.of(CityRule.DECAYING_POWER_CROSSINGS))
                .has(CityRule.DECAYING_POWER_CROSSINGS))
        .isFalse();
  }

  @Test
  void rejectsAnUnknownGameLevel() {
    assertThatIllegalArgumentException().isThrownBy(() -> options.withGameLevel(3));
  }

  @Test
  void restoringReplacesAnUnknownGameLevelByTheEasiestOne() {
    CityRecord file =
        new CityRecord(
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            7,
            0,
            500,
            0,
            /* autoBulldoze= */ false,
            /* autoBudget= */ true,
            /* autoGo= */ true,
            7,
            Speed.FAST,
            1,
            1,
            1,
            TaxYear.unbooked(7),
            /* scenario= */ null,
            /* chronicle= */ null,
            GameMode.CLASSIC,
            Set.of(),
            LoanBalance.NONE,
            /* goals= */ List.of(),
            /* run= */ null,
            ClassicHeader.NONE);

    assertThat(options.withNoDisasters(true).restoredFrom(file))
        .isEqualTo(
            new CityOptions(
                /* autoBulldoze= */ false,
                /* autoBudget= */ true,
                /* autoGo= */ true,
                Speed.FAST,
                /* noDisasters= */ true,
                0,
                GameMode.CLASSIC,
                Set.of(),
                Tuning.DEFAULT));
  }
}
