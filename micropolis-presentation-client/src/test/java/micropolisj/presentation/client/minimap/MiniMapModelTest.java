package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.map.MapState;
import org.junit.jupiter.api.Test;

class MiniMapModelTest {
  private final FakeViewport viewport = new FakeViewport();
  private final MiniMapModel model = new MiniMapModel(FixedMap.uniform((char) 0), viewport);

  @Test
  void startsWithAllZonesShown() {
    assertThat(model.getState()).isEqualTo(MapState.ALL);
  }

  @Test
  void startsWithTheViewOnTheCityCenter() {
    assertThat(viewport.getCalls())
        .containsExactly("center " + (3 + 1.0 / 3) + " " + (2 + 1.0 / 3));
  }

  @Test
  void reportsAChosenState() {
    AtomicInteger changes = new AtomicInteger();
    model.subscribe(changes::incrementAndGet);

    model.select(MapState.CRIME_OVERLAY);

    assertThat(changes).hasValue(1);
  }

  @Test
  void staysSilentWhenTheStateStays() {
    AtomicInteger changes = new AtomicInteger();
    model.subscribe(changes::incrementAndGet);

    model.select(MapState.ALL);

    assertThat(changes).hasValue(0);
  }

  @Test
  void reportsTheFrameWhenTheMainMapScrolls() {
    AtomicInteger changes = new AtomicInteger();
    model.subscribe(changes::incrementAndGet);

    viewport.scrollTo(new ViewFrame(5, 6, 3, 4));

    assertThat(changes).hasValue(1);
  }

  @Test
  void passesTheFrameOnAsItIs() {
    viewport.scrollTo(new ViewFrame(5, 6, 3, 4));

    assertThat(model.getViewport().frame()).isEqualTo(new ViewFrame(5, 6, 3, 4));
  }

  @Test
  void movesTheMainMapToAClickedPlace() {
    model.centerOn(7.25, 1.5);

    assertThat(viewport.getCalls()).contains("center 7.25 1.5");
  }

  @Test
  void panningIsLeftToTheMainMap() {
    model.pan(-1, 0, /* wholeScreen= */ true);

    assertThat(viewport.getCalls()).contains("pan -1 0 true");
  }

  @Test
  void centersTheViewOnAnotherCity() {
    model.showCity(FixedMap.uniform((char) 0));

    assertThat(viewport.getCalls()).hasSize(2);
  }

  @Test
  void stopsReportingWhenTheListenerLeaves() {
    AtomicInteger changes = new AtomicInteger();
    Runnable stop = model.subscribe(changes::incrementAndGet);
    stop.run();

    model.select(MapState.CRIME_OVERLAY);

    assertThat(changes).hasValue(0);
  }
}
