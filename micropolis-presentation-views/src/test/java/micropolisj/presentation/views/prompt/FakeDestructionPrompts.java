package micropolisj.presentation.views.prompt;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.Disaster;
import micropolisj.presentation.client.prompt.DestructionPrompts;

/** Answers the questions before destroying something the way a test tells it to. */
@Getter
public class FakeDestructionPrompts implements DestructionPrompts {
  @Setter private boolean disasterConfirmed;
  @Setter private boolean demolitionConfirmed;
  private final List<String> shown = new ArrayList<>();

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
