package micropolisj.gui;

import java.util.ArrayList;
import java.util.List;
import micropolisj.engine.Disaster;

/** Answers the questions before destroying something the way a test tells it to. */
class FakeDestructionPrompts implements DestructionPrompts {
  boolean disasterConfirmed;
  boolean demolitionConfirmed;
  final List<String> shown = new ArrayList<>();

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
