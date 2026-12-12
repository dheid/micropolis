package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.gui.render.MicropolisDrawingArea;
import org.junit.jupiter.api.Test;

// one method per behavior, and the fake records what it is told
@SuppressWarnings({"PMD.TooManyMethods", "PMD.AvoidFieldNameMatchingMethodName"})
class ToolControllerTest implements ToolController.Effects {
  private static final String LATER = "later";
  private static final String QUERIED = "query";

  private final Micropolis city = new Micropolis(new Random(1));
  private final MicropolisDrawingArea map = new MicropolisDrawingArea(city);
  private final List<String> events = new ArrayList<>();
  private final ToolController tools = new ToolController(map, () -> city, this);

  private boolean demolitionConfirmed;

  @Override
  public boolean confirmDemolition() {
    events.add("demolish?");
    return demolitionConfirmed;
  }

  @Override
  public void queried(int x, int y) {
    events.add(QUERIED);
  }

  @Override
  public void built() {
    events.add("built");
  }

  @Override
  public void message(MicropolisMessage message) {
    events.add(message.name());
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    events.add(sound.name());
  }

  private MouseEvent mouse(int id, int button, int x) {
    int modifiers = button == MouseEvent.BUTTON1 ? InputEvent.BUTTON1_DOWN_MASK : 0;
    int pixel = x * map.getTileWidth() + 1;
    return new MouseEvent(map, id, 0L, modifiers, pixel, pixel, 1, false, button);
  }

  private void click(int button) {
    tools.press(mouse(MouseEvent.MOUSE_PRESSED, button, 10));
    tools.release(mouse(MouseEvent.MOUSE_RELEASED, button, 10));
  }

  private void flatLand() {
    for (int x = 0; x < city.getWidth(); x++) {
      for (int y = 0; y < city.getHeight(); y++) {
        city.setTile(x, y, (char) 0);
      }
    }
    city.setFunds(1_000_000);
  }

  @Test
  void rightClickQueriesTheZone() {
    click(MouseEvent.BUTTON3);

    assertThat(events).containsExactly(QUERIED);
  }

  @Test
  void buildingPlaysASound() {
    flatLand();
    tools.select(MicropolisTool.ROADS);
    click(MouseEvent.BUTTON1);

    assertThat(events).containsExactly("BUILD", "built");
  }

  @Test
  void missingFundsAreExplained() {
    flatLand();
    city.setFunds(0);
    tools.select(MicropolisTool.ROADS);
    click(MouseEvent.BUTTON1);

    assertThat(events).containsExactly("INSUFFICIENT_FUNDS", "SORRY");
  }

  @Test
  void aCancelledStrokeBuildsNothing() {
    flatLand();
    tools.select(MicropolisTool.ROADS);
    tools.press(mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    tools.cancelStroke();
    tools.release(mouse(MouseEvent.MOUSE_RELEASED, MouseEvent.BUTTON1, 10));

    assertThat(events).isEmpty();
  }

  @Test
  void thereIsNothingToCancelWithoutAStroke() {
    assertThat(tools.cancelStroke()).isFalse();
  }

  @Test
  void postponesWorkUntilTheStrokeIsFinished() {
    tools.select(MicropolisTool.ROADS);
    tools.press(mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    tools.whenIdle(() -> events.add(LATER));

    assertThat(events).isEmpty();
  }

  @Test
  void runsPostponedWorkAfterTheStroke() {
    tools.select(MicropolisTool.ROADS);
    tools.press(mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    tools.whenIdle(() -> events.add(LATER));
    tools.release(mouse(MouseEvent.MOUSE_RELEASED, MouseEvent.BUTTON1, 10));

    assertThat(events).endsWith(LATER);
  }

  @Test
  void draggingTheQueryToolQueriesEveryNewTile() {
    tools.select(MicropolisTool.QUERY);
    tools.press(mouse(MouseEvent.MOUSE_PRESSED, MouseEvent.BUTTON1, 10));
    tools.drag(mouse(MouseEvent.MOUSE_DRAGGED, MouseEvent.BUTTON1, 11));

    assertThat(events).containsExactly(QUERIED, QUERIED);
  }

  private void bulldozePowerPlant() {
    flatLand();
    MicropolisTool.POWERPLANT.beginStroke(city, 10, 10).apply();
    tools.select(MicropolisTool.BULLDOZER);
    click(MouseEvent.BUTTON1);
  }

  @Test
  void keepsALargeBuildingWhenThePlayerDeclines() {
    bulldozePowerPlant();

    assertThat(events).containsExactly("demolish?");
  }

  @Test
  void bulldozesALargeBuildingOnceThePlayerConfirms() {
    demolitionConfirmed = true;
    bulldozePowerPlant();

    assertThat(events).containsExactly("demolish?", "BULLDOZE", "built");
  }
}
