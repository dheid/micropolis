package micropolisj.presentation.client.tutorial;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolFeedback;

/** Writes down what the tools tell the window. */
final class ReportedEffects implements ToolFeedback {
  private final List<String> calls = new ArrayList<>();

  List<String> told() {
    return List.copyOf(calls);
  }

  @Override
  public void queried(int x, int y) {
    calls.add("queried " + x + "," + y);
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    calls.add("asked");
    return CompletableFuture.completedFuture(false);
  }

  @Override
  public void built() {
    calls.add("built");
  }

  @Override
  public void message(MicropolisMessage message) {
    calls.add("message " + message);
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    calls.add("sound " + sound);
  }

  @Override
  public void builtWith(MicropolisTool tool, CityLocation location) {
    calls.add("built with " + tool);
  }

  @Override
  public void strokeGrew(CityLocation at) {
    calls.add("grew " + at.getX());
  }

  @Override
  public void applied(MicropolisTool tool, CityRect area) {
    calls.add("applied " + tool);
  }

  @Override
  public void playerActed() {
    calls.add("acted");
  }
}
