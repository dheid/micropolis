package micropolisj.presentation.playtest.control;

import java.util.Set;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.answer.Difficulty;
import micropolisj.presentation.playtest.answer.SaveOutcome;
import micropolisj.presentation.playtest.answer.StepOutcome;
import micropolisj.presentation.playtest.answer.StopReason;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Starts, keeps and advances the city of a session. */
public interface SessionControl {

  /** Founds a new city. */
  ActionOutcome found(long seed, @Nullable Difficulty chosen);

  /** Founds an empty city on the terrain of a sketch file. */
  ActionOutcome foundOnTerrain(long seed, String file) throws CommandException;

  /** Starts a scenario of the game with its city file and rules. */
  ActionOutcome startScenario(long seed, Scenario scenario);

  /** Sets the funds, only in a city founded on a terrain sketch. */
  ActionOutcome grantFunds(int amount) throws CommandException;

  /** Loads a city file. */
  ActionOutcome load(long seed, String file) throws CommandException;

  /** Saves the city. */
  SaveOutcome save(String file) throws CommandException;

  /** Lets the simulation run until it has done the steps or one of the stops happens. */
  StepOutcome step(int wanted, @Nullable Set<StopReason> stops) throws CommandException;
}
