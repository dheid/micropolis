package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.PlacedMessages;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

class PowerLossCheckpointTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final PlacedMessages messages = new PlacedMessages();

  private void week(int powered, int unpowered) {
    parts.getCensus().clear();
    parts.getCensus().add(CensusCounter.POWERED_ZONE, powered);
    parts.getCensus().add(CensusCounter.UNPOWERED_ZONE, unpowered);
    parts.getPowerGrid().getLossNotice().watch(parts.getCensus());
  }

  @Test
  void aCheckpointFromBeforeTheCountsForgetsThem() throws IOException {
    week(2000, 0);
    city.getStorage()
        .getCheckpoints()
        .restore(EarlierLayoutsTest.read(StateLayout.DISASTER_RESPITE));
    parts.getSettings().setMode(GameMode.MODERN);
    city.getCityEvents().subscribe(messages);

    week(0, 2000);

    assertThat(messages.getPlaces()).isEmpty();
  }
}
