package micropolisj.presentation.playtest.command;

import java.util.Set;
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

  /** Loads a city file. */
  ActionOutcome load(long seed, String file) throws CommandException;

  /** Saves the city. */
  SaveOutcome save(String file) throws CommandException;

  /** Lets the simulation run until it has done the steps or one of the stops happens. */
  StepOutcome step(int wanted, @Nullable Set<StopReason> stops) throws CommandException;
}
