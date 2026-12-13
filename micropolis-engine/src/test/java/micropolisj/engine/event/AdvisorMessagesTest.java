package micropolisj.engine.event;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Set;
import micropolisj.engine.CityListener;
import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The advice the player gets for a city full of unconnected zones and high taxes. */
class AdvisorMessagesTest {

  private static final Set<MicropolisMessage> RECEIVED = EnumSet.noneOf(MicropolisMessage.class);

  @BeforeAll
  static void simulateNeglectedCity() {
    Micropolis city = TestTown.flatCity(11);
    for (int y = 10; y < 40; y += 4) {
      for (int x = 10; x < 70; x += 4) {
        TestTown.buildOk(city, MicropolisTool.RESIDENTIAL, x, y);
      }
    }
    city.getBudget().setCityTax(15);
    city.getCityEvents()
        .addListener(
            new CityListener() {
              @Override
              public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
                RECEIVED.add(message);
              }

              @Override
              public void citySound(Sound sound, CityLocation loc) {
                // nothing to do
              }

              @Override
              public void fundsChanged() {
                // nothing to do
              }

              @Override
              public void optionsChanged() {
                // nothing to do
              }
            });
    TestTown.tick(city, 6000);
  }

  @ParameterizedTest
  @EnumSource(
      names = {
        "NEED_COM",
        "NEED_IND",
        "NEED_ROADS",
        "NEED_RAILS",
        "NEED_POWER",
        "BLACKOUTS",
        "HIGH_TAXES"
      })
  void advisesAboutTheProblem(MicropolisMessage message) {
    assertThat(RECEIVED).contains(message);
  }
}
