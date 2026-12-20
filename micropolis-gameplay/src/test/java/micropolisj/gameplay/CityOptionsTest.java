package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.persistence.ClassicHeader;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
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
                /* noDisasters= */ false,
                0,
                GameMode.CLASSIC));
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
                GameMode.CLASSIC));
  }
}
