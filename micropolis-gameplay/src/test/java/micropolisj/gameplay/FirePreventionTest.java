package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.LHTHR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.disaster.RandomDisasters;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule FIRE_PREVENTION: where the fire department covers well, chance starts no fire. */
class FirePreventionTest {

  private static final int FIRE_OUTCOME = 0;
  private static final int WELL_COVERED = 101;
  private static final int NOT_WELL_ENOUGH = 100;

  /** Still above 100 after the smoothing of the classic coverage. */
  private static final int HEAVILY_COVERED = 100_000;

  private final CountingDice dice = new CountingDice(FIRE_OUTCOME);

  /**
   * Strikes a house with a random fire; the dice pick the corner of the map, where a station gives
   * it the coverage.
   */
  private CityParts struck(GameMode mode, int coverage, boolean rule, CityListener listener) {
    CityParts parts = FlatParts.drawing(dice);
    parts.getSettings().setMode(mode);
    if (parts.getSettings().getOptions().noDisasters()) {
      parts.getSettings().toggleDisasters();
    }
    parts.getSettings().switchRule(CityRule.FIRE_PREVENTION, /* on= */ rule);
    parts.getSettings().switchRule(CityRule.ROAD_BOUND_COVERAGE, /* on= */ true);
    parts.getMap().setTile(0, 0, LHTHR);
    parts.getScans().getFireCoverage().addStation(0, 0, coverage);
    parts.getScans().spreadFireCoverage();
    parts.getCityEvents().subscribe(listener);
    new RandomDisasters(parts).strike();
    return parts;
  }

  private int tileAfter(GameMode mode, int coverage, boolean rule) {
    return struck(mode, coverage, rule, new MessageRecorder()).getMap().getTile(0, 0);
  }

  @Test
  void leavesAWellCoveredTileUnchanged() {
    assertThat(tileAfter(GameMode.MODERN, WELL_COVERED, /* rule= */ true)).isEqualTo(LHTHR);
  }

  @Test
  void sendsNoMessageForAPreventedFire() {
    MessageRecorder recorder = new MessageRecorder();

    struck(GameMode.MODERN, WELL_COVERED, /* rule= */ true, recorder);

    assertThat(recorder.getMessages()).isEmpty();
  }

  @Test
  void announcesNoDisasterForAPreventedFire() {
    DisasterWarningListener listener = new DisasterWarningListener(() -> 0);

    struck(GameMode.MODERN, WELL_COVERED, /* rule= */ true, listener);

    assertThat(listener.getProbedAtWarning()).isEmpty();
  }

  @Test
  void drawsNothingBeyondTheTileForAPreventedFire() {
    struck(GameMode.MODERN, WELL_COVERED, /* rule= */ true, new MessageRecorder());

    assertThat(dice.getDraws()).isEqualTo(4); // chance, outcome, column and row
  }

  @Test
  void burnsATileWithACoverageOfOneHundred() {
    assertThat(tileAfter(GameMode.MODERN, NOT_WELL_ENOUGH, /* rule= */ true)).isNotEqualTo(LHTHR);
  }

  @Test
  void burnsAWellCoveredTileWithTheRuleOff() {
    assertThat(tileAfter(GameMode.MODERN, WELL_COVERED, /* rule= */ false)).isNotEqualTo(LHTHR);
  }

  @Test
  void burnsAWellCoveredTileInTheClassicMode() {
    assertThat(tileAfter(GameMode.CLASSIC, HEAVILY_COVERED, /* rule= */ false)).isNotEqualTo(LHTHR);
  }
}
