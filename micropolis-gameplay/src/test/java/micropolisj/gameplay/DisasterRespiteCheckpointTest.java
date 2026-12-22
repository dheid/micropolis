package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.disaster.RandomDisasters;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What keeps the respite of the rule DISASTER_RESPITE, and what forgets it. */
class DisasterRespiteCheckpointTest {

  private static final int STRIKES = 30_000;

  private final Random random = new Random(1);
  private final CityParts parts = FlatParts.drawing(random);
  private final City city = new City(parts);
  private final RandomDisasters chance = new RandomDisasters(parts);
  private final DisasterWarningListener listener = new DisasterWarningListener(() -> 0);

  @BeforeEach
  void switchTheRuleOn() {
    parts.getSettings().setMode(GameMode.MODERN);
    if (parts.getSettings().getOptions().noDisasters()) {
      parts.getSettings().toggleDisasters();
    }
    parts.getSettings().switchRule(CityRule.DISASTER_RESPITE, /* on= */ true);
    parts.getClock().setCityTime(100);
  }

  private void strikeOften() {
    for (int strike = 0; strike < STRIKES; strike++) {
      chance.strike();
    }
  }

  /** Strikes until a disaster shows, with the rule off, which remembers the strike all the same. */
  private void strikeOnce() {
    parts.getSettings().switchRule(CityRule.DISASTER_RESPITE, /* on= */ false);
    parts.getCityEvents().subscribe(listener);
    while (listener.getProbedAtWarning().isEmpty()) {
      chance.strike();
    }
    parts.getSettings().switchRule(CityRule.DISASTER_RESPITE, /* on= */ true);
  }

  /** Whether chance leaves the city alone, so that it draws nothing from the generator. */
  private boolean isLeftAlone() {
    random.setSeed(5);
    chance.strike();
    int after = random.nextInt();
    random.setSeed(5);
    return random.nextInt() == after;
  }

  @Test
  void aCheckpointRestoresTheRespite() {
    strikeOnce();
    CityCheckpoint struck = city.getStorage().getCheckpoints().capture();
    city.getStorage().restore(city.getStorage().capture());

    city.getStorage().getCheckpoints().restore(struck);

    assertThat(isLeftAlone()).isTrue();
  }

  @Test
  void aCheckpointFromBeforeAStrikeEndsTheRespite() {
    CityCheckpoint calm = city.getStorage().getCheckpoints().capture();
    strikeOften();

    city.getStorage().getCheckpoints().restore(calm);

    assertThat(isLeftAlone()).isFalse();
  }

  @Test
  void aLoadedCityStartsWithoutARespite() throws IOException {
    strikeOnce();
    byte[] saved = city.getStorage().toBytes();

    city.getStorage().open(new ByteArrayInputStream(saved));

    assertThat(isLeftAlone()).isFalse();
  }
}
