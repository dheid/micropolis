package micropolisj.presentation.playtest.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import org.junit.jupiter.api.Test;

class FindingsTest {

  private static final Observation NEGATIVE =
      Observation.ofCity(Check.FUNDS, "NEGATIVE", "funds -1");

  private final Findings findings = new Findings();

  @Test
  void countsARepeatedFindingInsteadOfRepeatingIt() {
    findings.report(NEGATIVE, 3);
    findings.report(NEGATIVE, 4);

    assertThat(findings.all())
        .extracting(Finding::id, Finding::week, Finding::count, Finding::severity)
        .containsExactly(tuple("F1", 3, 2, Severity.BROKEN_INVARIANT));
  }

  @Test
  void handsOutANewFindingOnce() {
    findings.report(NEGATIVE, 3);
    findings.drainNew();
    findings.report(NEGATIVE, 4);

    assertThat(findings.drainNew()).isEmpty();
  }

  @Test
  void givesTheSameDefectOfAnotherRunTheSameFingerprint() {
    findings.report(NEGATIVE, 3);
    Findings other = new Findings();
    other.report(Observation.ofCity(Check.FUNDS, "NEGATIVE", "funds -500"), 90);

    assertThat(other.all().getFirst().fingerprint())
        .isEqualTo(findings.all().getFirst().fingerprint());
  }

  @Test
  void tellsDefectsAtDifferentPlacesApart() {
    findings.report(Observation.onTile(Check.TILE_VALUES, "UNKNOWN_TILE", 1, 2, "tile"), 0);
    findings.report(Observation.onTile(Check.TILE_VALUES, "UNKNOWN_TILE", 2, 1, "tile"), 0);

    assertThat(findings.all()).extracting(Finding::fingerprint).doesNotHaveDuplicates().hasSize(2);
  }

  @Test
  void anAnomalyIsNoDefect() {
    findings.report(Observation.ofCity(Check.SLOW_STEP, "SLOW_STEP", "900 ms"), 0);

    assertThat(findings.hasDefect()).isFalse();
  }

  @Test
  void aBrokenInvariantIsADefect() {
    findings.report(NEGATIVE, 0);

    assertThat(findings.hasDefect()).isTrue();
  }
}
