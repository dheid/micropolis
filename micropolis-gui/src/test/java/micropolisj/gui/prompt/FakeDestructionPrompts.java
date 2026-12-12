package micropolisj.gui.prompt;

import java.util.ArrayList;
import java.util.List;
import micropolisj.engine.Disaster;

/** Answers the questions before destroying something the way a test tells it to. */
public class FakeDestructionPrompts implements DestructionPrompts {
  public boolean disasterConfirmed;
  boolean demolitionConfirmed;
  public final List<String> shown = new ArrayList<>();

  @Override
  public boolean confirmDisaster(Disaster disaster) {
    shown.add(disaster.name() + "?");
    return disasterConfirmed;
  }

  @Override
  public boolean confirmDemolition() {
    shown.add("demolish?");
    return demolitionConfirmed;
  }
}
